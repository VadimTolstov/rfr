package io.student.rangiffler.data.fixture;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.report.FixtureReport;

/** Reports the complete user fixture tree in the scope of its owning test. */
public final class AllureUserFixture implements UserFixture {
  private final UserFixture origin;
  private final FixtureReport report;

  public AllureUserFixture(UserFixture origin, AllureExternalKey scope) {
    this(origin, scope, Allure.getLifecycle());
  }

  public AllureUserFixture(UserFixture origin, AllureExternalKey scope, AllureLifecycle lifecycle) {
    this.origin = origin;
    this.report = new FixtureReport(scope, lifecycle);
  }

  @Override
  public TestUser user() {
    return origin.user();
  }

  @Override
  public void create() {
    report.before("Создать пользователя " + origin.user().username(), origin::create);
  }

  @Override
  public void close() {
    report.after("Удалить пользователя " + origin.user().username(), origin::close);
  }
}
