package io.student.rangiffler.jupiter.probe;

import io.student.rangiffler.jupiter.condition.ProbeTargetCondition;
import io.student.rangiffler.jupiter.extension.DatabasePoolsExtension;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.testkit.engine.EngineExecutionResults;
import org.junit.platform.testkit.engine.EngineTestKit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** Runs browser targets in an isolated Jupiter engine and checks container cleanup. */
final class BrowserProbe {
  EngineExecutionResults run(Class<?> target) throws Exception {
    FutureTask<EngineExecutionResults> execution = new FutureTask<>(() -> EngineTestKit.engine("junit-jupiter")
        .selectors(selectClass(target))
        .configurationParameter(ProbeTargetCondition.PARAMETER, "true")
        .configurationParameter("junit.jupiter.extensions.autodetection.enabled", "true")
        .configurationParameter("junit.jupiter.extensions.autodetection.include", DatabasePoolsExtension.class.getName())
        .configurationParameter("junit.jupiter.extensions.store.close.autocloseable.enabled", "true")
        .configurationParameter("junit.jupiter.execution.parallel.enabled", "false")
        .execute());
    // Playwright 1.63 retains the closed Playwright instance in its ThreadLocal after an engine run.
    // Nested failures must not attach traces to the enclosing Allure test.
    Thread.ofVirtual()
        .inheritInheritableThreadLocals(false)
        .name("browser-probe-" + target.getSimpleName())
        .start(execution);
    try {
      EngineExecutionResults results = execution.get(3, TimeUnit.MINUTES);
      assertEquals(0, results.containerEvents().failed().count(), () -> results.containerEvents().failed().list().toString());
      return results;
    } finally {
      execution.cancel(true);
    }
  }

  Throwable failure(EngineExecutionResults results) {
    assertEquals(1, results.testEvents().failed().count());
    return results.testEvents().failed().list().getFirst()
        .getRequiredPayload(TestExecutionResult.class).getThrowable().orElseThrow();
  }
}
