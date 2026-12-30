package io.student.rangiffler.session.fixture;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.student.rangiffler.report.FixtureReport;

/** Reports the opening and closing of an additional browser session. */
public final class AllureSessionFixture<T> implements SessionFixture<T> {
  private final SessionFixture<T> origin;
  private final String name;
  private final FixtureReport report;

  public AllureSessionFixture(SessionFixture<T> origin, String name, AllureExternalKey scope) {
    this(origin, name, scope, Allure.getLifecycle());
  }

  public AllureSessionFixture(
      SessionFixture<T> origin, String name, AllureExternalKey scope, AllureLifecycle lifecycle
  ) {
    this.origin = origin;
    this.name = name;
    this.report = new FixtureReport(scope, lifecycle);
  }

  @Override
  public T session() {
    return origin.session();
  }

  @Override
  public void create() {
    report.before("Открыть сессию " + name, origin::create);
  }

  @Override
  public void close() {
    report.after("Закрыть сессию " + name, origin::close);
  }
}
