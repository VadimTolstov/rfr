package io.student.rangiffler.report;

import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.FixtureResult;
import io.qameta.allure.model.Status;
import io.qameta.allure.util.ResultsUtils;
import java.util.function.BiConsumer;

/** Records setup and teardown in the Allure scope of a single test invocation. */
public final class FixtureReport {
  private final AllureExternalKey scope;
  private final AllureLifecycle lifecycle;

  public FixtureReport(AllureExternalKey scope, AllureLifecycle lifecycle) {
    this.scope = scope;
    this.lifecycle = lifecycle;
  }

  public void before(String name, Runnable action) {
    run((key, result) -> lifecycle.startBeforeFixture(scope, key, result), name, action);
  }

  public void after(String name, Runnable action) {
    run((key, result) -> lifecycle.startAfterFixture(scope, key, result), name, action);
  }

  private void run(BiConsumer<AllureExternalKey, FixtureResult> start, String name, Runnable action) {
    AllureExternalKey key = AllureExternalKey.random(FixtureReport.class);
    start.accept(key, new FixtureResult().setName(name));
    try {
      action.run();
      lifecycle.updateFixture(key, fixture -> fixture.setStatus(Status.PASSED));
    } catch (RuntimeException | Error failure) {
      lifecycle.updateFixture(key, fixture -> {
        ResultsUtils.getStatus(failure).ifPresent(fixture::setStatus);
        ResultsUtils.getStatusDetails(failure).ifPresent(fixture::setStatusDetails);
        // JUnit also writes setup failures to the test result before Allure serializes the container.
        if (lifecycle.getCurrentRootKey().filter(key::equals).isPresent()) {
          lifecycle.updateTestMetadata(metadata ->
              metadata.getParameters().addAll(new SecretRedaction().hiddenParameters(fixture))
          );
        }
      });
      throw failure;
    } finally {
      lifecycle.stopFixture(key);
    }
  }
}
