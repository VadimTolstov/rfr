import assert from "node:assert/strict";
import { mkdir, mkdtemp, readFile, writeFile } from "node:fs/promises";
import { createRequire } from "node:module";
import { join } from "node:path";
import { test } from "node:test";
import config from "./allurerc.mjs";

const require = createRequire(new URL("./build/allure/allure3/package.json", import.meta.url));
const { AllureReport, resolveConfig } = require("@allurereport/core");

test("Allure groups failures and links to the current result, fixtures, retries and global errors", async () => {
  const directory = await mkdtemp(join(config.plugins.failures.options.results, "..", "failures-"));
  const results = join(directory, "results");
  const output = join(directory, "report");
  await mkdir(results);
  await mkdir(output);
  const write = (file, data) => writeFile(join(results, file), JSON.stringify(data));
  const result = (uuid, name, status, message, trace, start = 10) => write(uuid + "-result.json", {
    uuid, name, fullName: name, testCaseId: name, historyId: name, status, start, stop: start + 1,
    statusDetails: { message, trace },
  });
  const mismatch = "io.student.rangiffler.visual.ScreenshotMismatchError";
  await result("previous", "feed", "broken", "Transient failure", "", 1);
  await result("feed", "feed", "failed", "Mismatch D:\\work space\\suite\\shots\\feed.png", mismatch);
  await result("card", "card", "failed", "Mismatch /suite/shots/feed.png", mismatch);
  await result("login", "login", "broken", "Playwright\nmessage='Connection refused", "net::ERR_CONNECTION_REFUSED");
  await result("mysql", "mysql", "broken", "Database offline", "BadSqlGrammarException: CommunicationsException");
  await result("friend", "friend", "broken", "Invalid column", "SQLSyntaxErrorException");
  await result("ok", "profile", "passed", "", "");
  await write("setup-container.json", {
    uuid: "setup", children: ["login"], befores: [{ name: "Prepare", status: "broken" }],
  });
  await write("suite-globals.json", { errors: [{ message: "Suite failed" }] });
  const report = new AllureReport(await resolveConfig(config, {
    cwd: directory, output, plugins: { failures: { ...config.plugins.failures, options: { results } } },
  }));
  await report.start();
  await report.readDirectory(results);
  await report.done();
  const markdown = await readFile(join(output, "failures.md"), "utf8");
  assert.match(markdown, /^# Падения: 5 из 6$/m);
  assert.match(markdown, /## visual — 2\n\n### Mismatch …\/shots\/feed\.png — 2/);
  assert.match(markdown, /## stand — 2/);
  assert.match(markdown, /### Connection refused — 1/);
  assert.match(markdown, /## data — 1\n\n### Invalid column — 1/);
  assert.match(markdown, /результат: \[feed-result.json\]\(\.\.\/results\/feed-result.json\)/);
  assert.match(markdown, /ретрай broken: \[previous-result.json\]\(\.\.\/results\/previous-result.json\)/);
  assert.match(markdown, /фикстуры: \[setup-container.json\]\(\.\.\/results\/setup-container.json\) — «Prepare» broken/);
  assert.match(markdown, /Suite failed — \[suite-globals.json\]\(\.\.\/results\/suite-globals.json\)/);
  assert.doesNotMatch(markdown, /Transient failure|ok-result/);
});
