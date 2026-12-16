package io.student.rangiffler.jupiter.probe;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.jupiter.annotation.ProbeTarget;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.session.GuestSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.extension.ParameterResolutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Checks main-context parameter validation and the lifetime of session stubs. */
@Tag("ui")
public final class GqlStubsExtensionTest {
  private final BrowserProbe probe = new BrowserProbe();

  @Test
  @DisplayName("JUnit отклоняет два параметра GqlStubs основного контекста")
  void twoMainStubsFailTest() throws Exception {
    assertInstanceOf(ParameterResolutionException.class, probe.failure(probe.run(DuplicateStubsTarget.class)));
  }

  @Test
  @DisplayName("При дублировании GqlStubs сообщение подсказывает, как включить стабы сессии")
  void twoMainStubsPointToSessionStubs(TestReporter reporter) throws Exception {
    Throwable failure = probe.failure(probe.run(DuplicateStubsTarget.class));
    reporter.publishEntry("diagnostic", failure.getMessage());
    assertTrue(failure.getMessage().contains("@Session(useStubs = true)"), failure::getMessage);
  }

  @Test
  @DisplayName("Стабы доступны только в той гостевой сессии, где включён useStubs")
  void sessionStubsFollowUseStubs() throws Exception {
    assertEquals(1, probe.run(SessionOptionsTarget.class).testEvents().succeeded().count());
  }

  @Test
  @DisplayName("Стабы основного и дополнительного контекстов закрываются без ошибок")
  void stubsOfBothContextsCloseCleanly() throws Exception {
    assertEquals(1, probe.run(SessionStubsTarget.class).testEvents().succeeded().count());
  }
}

/** Compares the default and explicit stub options in the same invocation. */
@UiTest
@ProbeTarget
final class SessionOptionsTarget {
  @Test
  void receivesStubsOnlyWhenRequested(@Session GuestSession first, @Session(useStubs = true) GuestSession second) {
    assertTrue(first.stubs().isEmpty());
    assertTrue(second.stubs().isPresent());
  }
}

/** Checks the route bound to each context through the same endpoint. */
@UiTest
@ProbeTarget
final class SessionStubsTarget {
  @Test
  void isolatesRoutes(Page primary, GqlStubs stubs, Browser browser, @Session(useStubs = true) GuestSession guest) {
    stubs.add(route -> route.fulfill(new Route.FulfillOptions().setContentType("text/plain").setBody("primary")));
    guest.stubs().orElseThrow().add(
        route -> route.fulfill(new Route.FulfillOptions().setContentType("text/plain").setBody("guest"))
    );
    Page secondary = browser.contexts().stream()
        .filter(context -> context != primary.context())
        .findFirst().orElseThrow().pages().getFirst();
    String endpoint = TestConfig.apiUrl() + "/graphql";
    assertEquals("primary", primary.navigate(endpoint).text());
    assertEquals("guest", secondary.navigate(endpoint).text());
  }
}

/** Declares ambiguous primary stubs. */
@UiTest
@ProbeTarget
final class DuplicateStubsTarget {
  @Test
  void rejectsStubs(GqlStubs first, GqlStubs second) {
    fail("Duplicate GqlStubs parameters should be rejected");
  }
}
