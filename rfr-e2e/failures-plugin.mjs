import { readdir, readFile, writeFile } from "node:fs/promises";
import { createRequire } from "node:module";
import { join, relative, sep } from "node:path";

const require = createRequire(new URL("./build/allure/allure3/package.json", import.meta.url));
const { extractErrorMatchingData, matchCategory } = require("@allurereport/core-api");
const FAILED = new Set(["failed", "broken"]);
const UNCATEGORIZED = "Без категории";

/** Writes a Markdown index of Allure failures and their source artifacts. */
export default class FailuresPlugin {
  #results;
  #links;

  constructor(options = {}) {
    if (!options.results) {
      throw new Error("Failures plugin needs the results option with the allure-results directory");
    }
    this.#results = options.results;
    this.#links = options.links;
  }

  async done(context, store) {
    const files = await readdir(this.#results);
    const containers = await fixtures(this.#results, files);
    const tests = await store.allTestResults();
    const failures = tests.filter((test) => FAILED.has(test.status) && test.resolution !== "issue");
    const known = tests.filter((test) => FAILED.has(test.status) && test.resolution === "issue");
    const entries = await Promise.all(failures.map(async (test) => ({
      test,
      category: matchCategory(context.categories ?? [], extractErrorMatchingData(test))?.name ?? UNCATEGORIZED,
      message: headline(test.error?.message, test.error?.trace),
      retries: await store.retriesByTr(test),
    })));
    const link = (file) => `[${file}](${relative(context.output, join(this.#results, file)).split(sep).join("/")})`;
    const issues = await Promise.all(known.map(async (result) => {
      const issue = await store.resolutionIssueByTestResultId(result.id);
      const template = this.#links?.[issue?.type];
      if (!issue || !template) {
        throw new Error(`Configure the resolution link for ${result.fullName ?? result.name}`);
      }
      return [
        ...test({ test: result, retries: await store.retriesByTr(result) }, containers, link),
        `  - [#${issue.id}](${template.urlTemplate.replace("%s", encodeURIComponent(issue.id))})`,
      ];
    }));
    const order = [...(context.categories ?? []).map((definition) => definition.name), UNCATEGORIZED];
    const lines = [
      `# Падения: ${failures.length} из ${tests.length}`,
      "",
      `Результаты: \`${relative(context.output, this.#results).split(sep).join("/")}\`, ссылки ведут на JSON Allure относительно этого файла.`,
      ...order.flatMap((name) => section(name, entries.filter((entry) => entry.category === name), containers, link)),
      ...(issues.length ? ["", `## Известные проблемы — ${issues.length}`, "", ...issues.flat()] : []),
      ...globals(await errors(this.#results, files), link),
    ];
    await writeFile(join(context.output, "failures.md"), `${lines.join("\n")}\n`);
  }
}

const section = (name, entries, containers, link) => {
  if (entries.length === 0) {
    return [];
  }
  const groups = Map.groupBy(entries, (entry) => entry.message);
  return [
    "",
    `## ${name} — ${entries.length}`,
    ...[...groups.entries()]
      .sort(([, left], [, right]) => right.length - left.length)
      .flatMap(([message, group]) => [
        "",
        `### ${message} — ${group.length}`,
        "",
        ...group
          .sort((left, right) => (left.test.fullName ?? "").localeCompare(right.test.fullName ?? ""))
          .flatMap((entry) => test(entry, containers, link)),
      ]),
  ];
};

const test = ({ test, retries }, containers, link) => {
  const file = test.sourceMetadata?.metadata?.originalFileName;
  const step = test.steps.find((item) => item.type === "step" && FAILED.has(item.status));
  return [
    `- **${test.status}** \`${test.fullName ?? test.name}\` — ${test.name}`,
    ...(step ? [`  - шаг: ${headline(step.name)}`] : []),
    ...(file ? [`  - результат: ${link(file)}`] : []),
    ...(containers.get(uuid(file)) ?? []).map((container) => `  - фикстуры: ${link(container.file)} — ${container.fixtures}`),
    ...retries
      .filter((retry) => retry.sourceMetadata?.metadata?.originalFileName)
      .map((retry) => `  - ретрай ${retry.status}: ${link(retry.sourceMetadata.metadata.originalFileName)}`),
  ];
};

const globals = (errors, link) => errors.length === 0
  ? []
  : ["", `## Глобальные ошибки — ${errors.length}`, "", ...errors.map((error) => `- ${headline(error.message)} — ${link(error.file)}`)];

const HEADLINE = 120;
const PATH = /(?<=^|\s)(?:[A-Za-z]:)?[\\/](?:[^\\/:,;\r\n]*[^\s\\/:,;][\\/])*[^\s\\/:,;]+/g;

const headline = (message, trace) => {
  const column = trace?.match(/^Caused by: java\.sql\.SQLSyntaxErrorException: (Unknown column '[\w.]+' in 'field list')$/m);
  if (column) {
    return shortened(column[1]);
  }
  const lines = (message ?? "").split("\n").map((line) => line.trim());
  const line = lines.map((text) => text.match(/^message='(.+)$/)?.[1]).find(Boolean) ?? lines.find(Boolean);
  return line ? shortened(line.replace(PATH, (path) => `…/${path.split(/[\\/]/).slice(-2).join("/")}`))
    : "Без сообщения";
};

const shortened = (text) => {
  if (text.length <= HEADLINE) {
    return text;
  }
  const cut = text.slice(0, HEADLINE - 2);
  return `${cut.slice(0, cut.lastIndexOf(" ") >= HEADLINE / 2 ? cut.lastIndexOf(" ") : cut.length).trimEnd()} …`;
};

const uuid = (file) => file?.replace(/-result\.json$/, "");

const json = async (directory, file) => JSON.parse(await readFile(join(directory, file), "utf8"));

const fixtures = async (directory, files) => {
  const index = new Map();
  for (const file of files.filter((name) => name.endsWith("-container.json"))) {
    const container = await json(directory, file);
    const described = [...(container.befores ?? []), ...(container.afters ?? [])]
      .map((fixture) => `«${fixture.name}» ${fixture.status}`);
    if (described.length > 0) {
      (container.children ?? []).forEach((child) => index.set(child, [
        ...(index.get(child) ?? []),
        { file, fixtures: described.join(", ") },
      ]));
    }
  }
  return index;
};

const errors = async (directory, files) => (await Promise.all(files
  .filter((name) => name.endsWith("-globals.json"))
  .map(async (file) => ((await json(directory, file)).errors ?? []).map((error) => ({ ...error, file })))))
  .flat();
