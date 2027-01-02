package io.student.rangiffler.jupiter.probe;

import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.FileSystemResultsWriter;
import io.qameta.allure.model.Parameter;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import io.qameta.allure.model.TestResult;
import io.qameta.allure.util.ResultsUtils;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.session.fixture.AllureSessionFixture;
import io.student.rangiffler.session.fixture.SessionFixture;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the serialized session fixtures after a failed sign-in. */
final class AllureSessionFixtureTest {
  @Test
  @DisplayName("При ошибке входа Allure сохраняет шаг, причину и закрытие сессии в области теста")
  void reportsFailedLoginAndCleanup(@TempDir Path directory) throws IOException {
    var lifecycle = new AllureLifecycle(new FileSystemResultsWriter(directory));
    var scope = AllureExternalKey.random(AllureSessionFixtureTest.class);
    lifecycle.registerScope(scope);
    var key = AllureExternalKey.random(AllureSessionFixtureTest.class);
    var result = new TestResult().setName("Owner");
    lifecycle.scheduleTest(List.of(scope), key, result);
    lifecycle.startTest(key);
    String password = TestUser.unique().password();
    var failure = new AssertionError("Login rejected during fill(" + password + ")");
    try (var fixture = new AllureSessionFixture<>(
        new Login(lifecycle, failure, password), "actor", scope, lifecycle
    )) {
      assertSame(failure, assertThrows(AssertionError.class, fixture::create));
    }
    lifecycle.updateTest(key, test -> {
      test.setStatus(Status.FAILED);
      ResultsUtils.getStatusDetails(failure).ifPresent(test::setStatusDetails);
    });
    lifecycle.stopTest(key);
    lifecycle.writeTest(key);
    lifecycle.writeScope(scope);
    String content = Files.readString(directory.resolve(result.getUuid() + "-result.json"));
    try (var files = Files.list(directory)) {
      String container = Files.readString(files.filter(file -> file.toString().endsWith("-container.json"))
          .findFirst().orElseThrow());
      var mapper = JsonMapper.builder().build();
      var json = mapper.readTree(container);
      assertAll(
          () -> assertFalse(content.contains(password), "Test diagnostics must not expose the session password"),
          () -> assertFalse(container.contains(password), "Fixture diagnostics must not expose the session password"),
          () -> assertTrue(mapper.readTree(content).at("/statusDetails/message").asString().contains("fill(******)")),
          () -> assertEquals(result.getUuid(), json.at("/children/0").asString()),
          () -> assertEquals("Открыть сессию actor", json.at("/befores/0/name").asString()),
          () -> assertEquals("failed", json.at("/befores/0/status").asString()),
          () -> assertTrue(json.at("/befores/0/statusDetails/message").asString().contains("fill(******)")),
          () -> assertEquals("Sign in", json.at("/befores/0/steps/0/name").asString()),
          () -> assertEquals("Закрыть сессию actor", json.at("/afters/0/name").asString()),
          () -> assertEquals("passed", json.at("/afters/0/status").asString()),
          () -> assertEquals("Close context", json.at("/afters/0/steps/0/name").asString()),
          () -> assertTrue(lifecycle.getCurrentExecutableKey().isEmpty())
      );
    }
  }

  /** Models a context that needs cleanup even when sign-in fails. */
  private record Login(AllureLifecycle lifecycle, AssertionError failure, String password) implements SessionFixture<String> {
    @Override
    public String session() {
      throw new IllegalStateException("Sign in before requesting the session");
    }

    @Override
    public void create() {
      lifecycle.logStep(
          new StepResult().setName("Sign in").setStatus(Status.FAILED).setParameters(
              List.of(new Parameter().setName("password").setMode(Parameter.Mode.MASKED).setValue(password))
          )
      );
      throw failure;
    }

    @Override
    public void close() {
      lifecycle.logStep(
          lifecycle.getCurrentExecutableKey().orElseThrow(), new StepResult().setName("Close context").setStatus(Status.PASSED)
      );
    }
  }
}
