package io.student.rangiffler.report;

import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.FileSystemResultsWriter;
import io.qameta.allure.model.FixtureResult;
import io.qameta.allure.model.Parameter;
import io.qameta.allure.model.StatusDetails;
import io.qameta.allure.model.StepResult;
import io.qameta.allure.model.TestResult;
import io.student.rangiffler.data.TestUser;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the actual JSON written through Allure's ServiceLoader listeners. */
final class SecretRedactionTest {
  @Test
  @DisplayName("Скрытые параметры вложенного шага исчезают из всего результата теста")
  void masksNestedValues(@TempDir Path directory) throws IOException {
    AllureLifecycle lifecycle = new AllureLifecycle(new FileSystemResultsWriter(directory));
    AllureExternalKey key = AllureExternalKey.random(SecretRedactionTest.class);
    TestUser user = TestUser.unique();
    String secret = user.password();
    StepResult inner = new StepResult().setName("inner").setParameters(
        List.of(new Parameter().setMode(Parameter.Mode.HIDDEN).setValue(secret))
    );
    TestResult result = new TestResult().setName("Login " + secret)
        .setParameters(List.of(new Parameter().setName("user").setValue(user.toString())))
        .setStatusDetails(new StatusDetails().setMessage(secret).setTrace("trace " + secret)
            .setActual("received " + secret).setExpected("expected " + secret))
        .setSteps(List.of(new StepResult().setName("outer " + secret).setSteps(List.of(inner))));
    lifecycle.scheduleTest(key, result);
    lifecycle.startTest(key);
    lifecycle.stopTest(key);
    lifecycle.writeTest(key);
    String content = Files.readString(directory.resolve(result.getUuid() + "-result.json"));
    var json = JsonMapper.builder().build().readTree(content);
    assertAll(
        () -> assertFalse(content.contains(secret)),
        () -> assertTrue(json.at("/parameters/0/value").asString().contains(user.username())),
        () -> assertEquals("Login ******", json.get("name").asString()),
        () -> assertEquals("outer ******", json.at("/steps/0/name").asString()),
        () -> assertEquals("******", json.at("/steps/0/steps/0/parameters/0/value").asString()),
        () -> assertEquals("trace ******", json.at("/statusDetails/trace").asString()),
        () -> assertTrue(json.at("/statusDetails/actual").asString().equals("received ******"), "Mask actual"),
        () -> assertTrue(json.at("/statusDetails/expected").asString().equals("expected ******"), "Mask expected")
    );
  }

  @Test
  @DisplayName("Маскировка действует на обе фазы фикстуры и учитывает совпадающие начала значений")
  void masksFixtureValues(@TempDir Path directory) throws IOException {
    AllureLifecycle lifecycle = new AllureLifecycle(new FileSystemResultsWriter(directory));
    AllureExternalKey scope = AllureExternalKey.random(SecretRedactionTest.class);
    AllureExternalKey key = AllureExternalKey.random(SecretRedactionTest.class);
    String secret = TestUser.unique().password();
    lifecycle.registerScope(scope);
    lifecycle.startBeforeFixture(scope, key, new FixtureResult().setName("before").setParameters(List.of(
        new Parameter().setMode(Parameter.Mode.HIDDEN).setValue(secret),
        new Parameter().setMode(Parameter.Mode.MASKED).setValue(secret + "_invalid")
    )));
    lifecycle.stopFixture(key);
    lifecycle.startAfterFixture(scope, key, new FixtureResult().setName("after " + secret + "_invalid"));
    lifecycle.stopFixture(key);
    lifecycle.writeScope(scope);
    try (var files = Files.list(directory)) {
      String content = Files.readString(files.findFirst().orElseThrow());
      var json = JsonMapper.builder().build().readTree(content);
      assertAll(
          () -> assertFalse(content.contains(secret)),
          () -> assertEquals("******", json.at("/befores/0/parameters/1/value").asString()),
          () -> assertEquals("after ******", json.at("/afters/0/name").asString())
      );
    }
  }

  @Test
  @DisplayName("Строковое представление пользователя и его связей не раскрывает пароли")
  void protectsRelatedUsers() {
    TestUser friend = TestUser.unique();
    TestUser user = TestUser.unique().withOutcomeInvitations(List.of(friend));
    assertAll(
        () -> assertFalse(user.toString().contains(user.password())),
        () -> assertFalse(user.toString().contains(friend.password())),
        () -> assertTrue(user.toString().contains(friend.username()))
    );
  }
}
