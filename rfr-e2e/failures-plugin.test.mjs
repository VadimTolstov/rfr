import assert from "node:assert/strict";
import { mkdir, mkdtemp, readFile, writeFile } from "node:fs/promises";
import { createRequire } from "node:module";
import { join } from "node:path";
import { test } from "node:test";
import config, { photoDeletion } from "./allurerc.mjs";

const require = createRequire(new URL("./build/allure/allure3/package.json", import.meta.url));
const { AllureReport, resolveConfig } = require("@allurereport/core");

test("Allure groups failures and links to the current result, fixtures, retries and global errors", async () => {
  const directory = await mkdtemp(join(config.plugins.failures.options.results, "..", "failures-"));
  const results = join(directory, "results");
  const output = join(directory, "report");
  await mkdir(results);
  await mkdir(output);
  const write = (file, data) => writeFile(join(results, file), JSON.stringify(data));
  const result = (uuid, name, status, message, trace, start = 10, steps = []) => write(uuid + "-result.json", {
    uuid, name, fullName: name, testCaseId: name, historyId: name, status, start, stop: start + 1, steps,
    statusDetails: { message, trace },
  });
  const mismatch = "io.student.rangiffler.visual.ScreenshotMismatchError";
  await result("previous", "feed", "broken", "Transient failure", "", 1);
  await result("feed", "feed", "failed", "Mismatch D:\\work space\\suite\\shots\\feed.png", mismatch);
  await result("card", "card", "failed", "Mismatch /suite/shots/feed.png", mismatch, 10, [
    { name: "Open feed", status: "passed" },
    { name: "Compare Amsterdam to Paris", status: "failed" },
  ]);
  await result("login", "login", "broken", "Playwright\nmessage='Connection refused", "net::ERR_CONNECTION_REFUSED");
  await result("mysql", "mysql", "broken", "Database offline", "BadSqlGrammarException: CommunicationsException");
  await result("friend", "friend", "broken", "Invalid column", "SQLSyntaxErrorException");
  const insert = "PreparedStatementCallback; bad SQL grammar [INSERT INTO friendship";
  const missing = (column) => "BadSqlGrammarException\r\n" +
    `Caused by: java.sql.SQLSyntaxErrorException: Unknown column '${column}' in 'field list'\r\n`;
  await result("requester", "requester", "broken", insert, missing("requester_typo_id"));
  await result("recipient", "recipient", "broken", insert, missing("requester_typo_id"));
  await result("address", "address", "broken", insert, missing("addressee_typo_id"));
  const deletion = photoDeletion("42");
  const message = 'Locator expected to have count\nExpected: 0\nReceived: 1\n\nCall log:\ngetByText("Амстердам!")';
  await result("known", deletion.testCaseId[0], "failed", message, "");
  await result("other", "other", "failed", message, "");
  await write("paris-result.json", {
    uuid: "paris", name: "Paris", testCaseId: deletion.testCaseId[0], historyId: "paris", status: "failed",
    parameters: [{ name: "city", value: "Paris" }],
    statusDetails: { message: message.replace("Амстердам!", "Париж!") },
  });
  await result("ok", "profile", "passed", "", "");
  await write("setup-container.json", {
    uuid: "setup", children: ["login"], befores: [{ name: "Prepare", status: "broken" }],
  });
  await write("suite-globals.json", { errors: [{ message: "Suite failed" }] });
  const report = new AllureReport(await resolveConfig({
    ...config,
    resolutions: {
      knownIssuesPath: join(directory, "known-issues.json"),
      links: config.resolutions.links,
      rules: [deletion],
    },
  }, {
    cwd: directory,
    output,
    plugins: { failures: { ...config.plugins.failures, options: { ...config.plugins.failures.options, results } } },
  }));
  await report.start();
  await report.readDirectory(results);
  await report.done();
  const markdown = await readFile(join(output, "failures.md"), "utf8");
  assert.match(markdown, /^# Падения: 10 из 12$/m);
  const [fresh, known] = markdown.split("## Известные проблемы — 1");
  assert.match(fresh, /other-result\.json/);
  assert.match(fresh, /paris-result\.json/);
  assert.doesNotMatch(fresh, /known-result\.json/);
  assert.match(known, /known-result\.json/);
  assert.match(known, /\[#42\]\(https:\/\/github\.com\/VadimTolstov\/rfr\/issues\/42\)/);
  assert.match(markdown, /## visual — 2\n\n### Mismatch …\/shots\/feed\.png — 2/);
  assert.match(markdown, /шаг: Compare Amsterdam to Paris/);
  assert.doesNotMatch(markdown, /шаг: Open feed/);
  assert.match(markdown, /## stand — 2/);
  assert.match(markdown, /### Connection refused — 1/);
  const data = markdown.split("## data — 4\n")[1].split("\n## ")[0];
  assert.match(data, /### Invalid column — 1/);
  assert.match(data, /### Unknown column 'requester_typo_id' in 'field list' — 2/);
  assert.match(data, /### Unknown column 'addressee_typo_id' in 'field list' — 1/);
  assert.match(markdown, /результат: \[feed-result.json\]\(\.\.\/results\/feed-result.json\)/);
  assert.match(markdown, /ретрай broken: \[previous-result.json\]\(\.\.\/results\/previous-result.json\)/);
  assert.match(markdown, /фикстуры: \[setup-container.json\]\(\.\.\/results\/setup-container.json\) — «Prepare» broken/);
  assert.match(markdown, /Suite failed — \[suite-globals.json\]\(\.\.\/results\/suite-globals.json\)/);
  assert.doesNotMatch(markdown, /Transient failure|ok-result/);
});
