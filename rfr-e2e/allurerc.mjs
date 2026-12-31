import { fileURLToPath } from "node:url";

const links = {
  github: {
    nameTemplate: "#%s",
    urlTemplate: "https://github.com/VadimTolstov/rfr/issues/%s",
  },
};

export const photoDeletion = (id) => ({
  resolution: "issue",
  issue: { type: "github", id },
  testCaseId: [
    "[engine:junit-jupiter]/[class:io.student.rangiffler.test.travels.PhotoDeletionTest]/" +
      "[method:deletedPhotoStaysRemovedAfterReload(io.student.rangiffler.data.TestUser, com.microsoft.playwright.Page)]",
  ],
  messageRegexp: /^Locator expected to have count\r?\nExpected: 0\r?\nReceived: 1\r?\n[\s\S]*getByText\("Амстердам!"/.source,
});

export default {
  resolutions: {
    knownIssuesPath: fileURLToPath(new URL("build/known-issues.json", import.meta.url)),
    links,
    rules: [photoDeletion("13")],
  },
  output: fileURLToPath(new URL("build/reports/allure-report/allureReport", import.meta.url)),
  plugins: {
    awesome: {
      options: {
        singleFile: false,
      },
    },
    failures: {
      import: fileURLToPath(new URL("failures-plugin.mjs", import.meta.url)),
      options: {
        results: fileURLToPath(new URL("build/allure-results", import.meta.url)),
        links,
      },
    },
  },
  categories: [
    {
      name: "visual",
      matchers: {
        statuses: ["failed"],
        trace: /io\.student\.rangiffler\.visual\.ScreenshotMismatchError/,
      },
    },
    {
      name: "stand",
      matchers: {
        statuses: ["failed", "broken"],
        trace: /net::ERR_|ECONNREFUSED|Connection refused|CommunicationsException|CannotGetJdbcConnectionException/,
      },
    },
    {
      name: "data",
      matchers: {
        statuses: ["broken"],
        trace: /BadSqlGrammarException|SQLSyntaxErrorException|DataIntegrityViolationException/,
      },
    },
  ],
};
