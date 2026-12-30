package io.student.rangiffler.jupiter.probe;

import com.p6spy.engine.common.ConnectionInformation;
import com.p6spy.engine.common.PreparedStatementInformation;
import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.FileSystemResultsWriter;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.data.db.AllureSql;
import io.student.rangiffler.data.db.Jdbc;
import io.student.rangiffler.data.fixture.AllureUserFixture;
import io.student.rangiffler.data.fixture.UserFixture;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the fixture and SQL reporting boundary without opening a database connection. */
final class AllureUserFixtureTest {
  @Test
  @DisplayName("После ошибки SQL отчёт сохраняет причину сбоя и успешную очистку пользователя")
  void reportsFailedSetupAndCleanup(@TempDir Path directory) throws IOException {
    AllureLifecycle lifecycle = new AllureLifecycle(new FileSystemResultsWriter(directory));
    AllureExternalKey scope = AllureExternalKey.random(AllureUserFixtureTest.class);
    lifecycle.registerScope(scope);
    lifecycle.addTestToScope(scope, "owner");
    TestUser user = TestUser.unique();
    var failure = new IllegalStateException("Cannot create account");
    try (var fixture = new AllureUserFixture(
        new Account(user, new AllureSql(lifecycle), failure), scope, lifecycle
    )) {
      assertSame(failure, assertThrows(IllegalStateException.class, fixture::create));
    }
    lifecycle.writeScope(scope);
    try (var files = Files.list(directory)) {
      String content = Files.readString(files.findFirst().orElseThrow());
      var json = JsonMapper.builder().build().readTree(content);
      var setup = json.at("/befores/0");
      var cleanup = json.at("/afters/0");
      assertAll(
          () -> assertEquals("owner", json.at("/children/0").asString()),
          () -> assertEquals("Создать пользователя " + user.username(), setup.get("name").asString()),
          () -> assertEquals("broken", setup.get("status").asString()),
          () -> assertEquals("failed", setup.at("/steps/0/status").asString()),
          () -> assertTrue(setup.at("/steps/0/statusDetails/message").asString().contains("Duplicate account")),
          () -> assertFalse(content.contains(user.password())),
          () -> assertEquals("Удалить пользователя " + user.username(), cleanup.get("name").asString()),
          () -> assertEquals("passed", cleanup.get("status").asString()),
          () -> assertEquals("passed", cleanup.at("/steps/0/status").asString()),
          () -> assertTrue(cleanup.at("/steps/0/name").asString().contains(user.username())),
          () -> assertTrue(lifecycle.getCurrentExecutableKey().isEmpty())
      );
    }
  }

  /** Emits JDBC events for a failed insert and the subsequent cleanup. */
  private record Account(TestUser user, AllureSql listener, IllegalStateException failure) implements UserFixture {
    @Override
    public void create() {
      var statement = statement("sql/auth/insert_user.sql");
      statement.setParameterValue(1, UUID.randomUUID().toString());
      statement.setParameterValue(2, user.username());
      statement.setParameterValue(3, user.password());
      listener.onAfterAnyExecute(statement, 0, new SQLException("Duplicate account"));
      throw failure;
    }

    @Override
    public void close() {
      var statement = statement("sql/auth/delete_user.sql");
      statement.setParameterValue(1, user.username());
      listener.onAfterAnyExecute(statement, 0, null);
    }

    private PreparedStatementInformation statement(String resource) {
      return new PreparedStatementInformation(
          ConnectionInformation.fromDataSource(new DriverManagerDataSource()),
          Jdbc.loadSql(resource).replaceAll(":\\w+", "?")
      );
    }
  }
}
