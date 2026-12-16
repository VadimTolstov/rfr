package io.student.rangiffler.jupiter.probe;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.data.db.ApiProfile;
import io.student.rangiffler.data.db.AuthAccount;
import io.student.rangiffler.jupiter.annotation.ProbeTarget;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.jupiter.extension.SessionExtension;
import io.student.rangiffler.jupiter.probe.UserExtensionTest.UserTakenByIndex;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.engine.reporting.ReportEntry;
import org.junit.platform.testkit.engine.EngineExecutionResults;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Observes session isolation and fixture cleanup through Jupiter and Playwright's public APIs. */
@Tag("ui")
public final class SessionExtensionTest {
  private final BrowserProbe probe = new BrowserProbe();

  @Test
  @DisplayName("JUnit отклоняет два параметра Page основного контекста")
  void shouldRejectDuplicatePages() throws Exception {
    assertTrue(assertInstanceOf(ParameterResolutionException.class, probe.failure(probe.run(DuplicatePagesTarget.class)))
        .getMessage().contains("allows only one"));
  }

  @Test
  @DisplayName("Гость получает отдельный контекст с настроенным test-id и открытой публичной страницей")
  void shouldOpenAndCloseGuestSession() throws Exception {
    EngineExecutionResults results = probe.run(GuestSessionTarget.class);
    assertEquals(1, results.testEvents().succeeded().count());
  }

  @Test
  @DisplayName("JUnit передаёт авторизованную сессию и удаляет её пользователя после теста")
  void shouldOpenAndCloseUserSession() throws Exception {
    EngineExecutionResults results = probe.run(UserSessionTarget.class);
    assertEquals(1, results.testEvents().succeeded().count());
    assertAbsent(entries(results).get("username"));
  }

  @Test
  @DisplayName("JUnit подготавливает отдельного пользователя для каждого аннотированного параметра")
  void shouldPrepareSeparateUsers() throws Exception {
    EngineExecutionResults results = probe.run(SeparateUsersTarget.class);
    assertEquals(1, results.testEvents().succeeded().count());
    Map<String, String> entries = entries(results);
    assertAbsent(entries.get("primary-user"));
    assertAbsent(entries.get("session-user"));
  }

  @Test
  @DisplayName("Контекст и пользователь освобождаются после ошибки в теле теста")
  void shouldCloseFailedSession() throws Exception {
    EngineExecutionResults results = probe.run(FailedSessionTarget.class);
    assertEquals("Intentional session probe failure", probe.failure(results).getMessage());
    assertAbsent(entries(results).get("username"));
  }

  @ParameterizedTest
  @ValueSource(classes = {MissingSessionUserTarget.class, UnsupportedSessionTypeTarget.class})
  @DisplayName("JUnit отклоняет несовместимые объявления сессий без открытия нового контекста")
  void shouldRejectInvalidSession(Class<?> target) throws Exception {
    assertInvalidSession(probe.run(target));
  }

  @Test
  @DisplayName("JUnit удаляет пользователя после отклонения гостевой сессии с @User")
  void shouldRemoveUserFromInvalidGuestSession() throws Exception {
    EngineExecutionResults results = probe.run(UnexpectedSessionUserTarget.class);
    assertInvalidSession(results);
    assertAbsent(entries(results).get("username"));
  }

  @Test
  @DisplayName("Подключённое к классу расширение пропускает тест без параметра сессии")
  void shouldIgnoreTestWithoutSession() throws Exception {
    EngineExecutionResults results = probe.run(NoSessionTarget.class);
    assertEquals(1, results.testEvents().succeeded().count());
    assertEquals("1", entries(results).get("open-contexts"));
  }

  private Map<String, String> entries(EngineExecutionResults results) {
    Map<String, String> entries = new HashMap<>();
    results.allEvents().reportingEntryPublished().list().stream()
        .map(event -> event.getRequiredPayload(ReportEntry.class))
        .forEach(entry -> entries.putAll(entry.getKeyValuePairs()));
    return entries;
  }

  private void assertAbsent(String username) {
    assertNotNull(username, "The target must report the username whose cleanup is checked");
    assertFalse(new AuthAccount(username, "unused-for-existence-check").exists());
    assertFalse(new ApiProfile(username).exists());
  }

  private void assertInvalidSession(EngineExecutionResults results) {
    assertTrue(assertInstanceOf(ParameterResolutionException.class, probe.failure(results))
        .getMessage().contains("must be GuestSession without @User or UserSession with @User"));
    assertEquals("1", entries(results).get("open-contexts"));
  }
}

/** Observes guest navigation, selector configuration and cleanup before browser shutdown. */
@UiTest
@ProbeTarget
final class GuestSessionTarget {
  /** Exercises a session in a test that inherits Playwright from its enclosing class. */
  @Nested
  class GuestJourney {
    @Test
    void opensGuestLanding(Page primary, Browser browser, @Session GuestSession guest) {
      assertTrue(guest.stubs().isEmpty());
      assertEquals(2, browser.contexts().size());
      BrowserContext context = browser.contexts().stream().filter(candidate -> candidate != primary.context()).findFirst().orElseThrow();
      guest.landingPage().checkThatLoginIsVisible();
      Page page = context.pages().getFirst();
      assertThat(page).hasURL(LandingPage.URL);
      // The guest landing has no test IDs, so a synthetic element isolates the Playwright option under test.
      page.setContent("<button " + TestConfig.testIdAttribute() + "='guest-probe'>Probe</button>");
      assertThat(page.getByTestId("guest-probe")).isVisible();
    }

    @AfterAll
    static void confirmsContextsClosed(Browser browser) {
      assertTrue(browser.contexts().isEmpty());
    }
  }
}

/** Observes the authenticated page and cleanup before browser shutdown. */
@UiTest
@ProbeTarget
final class UserSessionTarget {
  @Test
  void opensUserMainPage(Browser browser, @Session(useStubs = true) @User UserSession user, TestReporter reporter) {
    assertTrue(user.stubs().isPresent());
    assertEquals(2, browser.contexts().size());
    assertTrue(new AuthAccount(user.user().username(), user.user().password()).exists());
    assertTrue(new ApiProfile(user.user().username()).exists());
    reporter.publishEntry("username", user.user().username());
    assertSame(user.mainPage(), user.mainPage());
    user.mainPage().checkThatMainElementsVisible();
  }

  @AfterAll
  static void confirmsContextsClosed(Browser browser) {
    assertTrue(browser.contexts().isEmpty());
  }
}

/** Observes index-based binding across browser and data parameters. */
@UiTest
@ProbeTarget
final class SeparateUsersTarget {
  @Test
  void receivesSeparateUsers(@User TestUser primary, @User @Session UserSession user, TestReporter reporter) {
    assertTrue(user.stubs().isEmpty());
    assertNotEquals(primary.username(), user.user().username());
    assertTrue(new AuthAccount(primary.username(), primary.password()).exists());
    assertTrue(new AuthAccount(user.user().username(), user.user().password()).exists());
    reporter.publishEntry(Map.of("primary-user", primary.username(), "session-user", user.user().username()));
  }
}

/** Exercises cleanup when the test invocation fails. */
@UiTest
@ProbeTarget
final class FailedSessionTarget {
  @Test
  void failsAfterSignIn(Browser browser, @Session @User UserSession user, TestReporter reporter) {
    assertEquals(2, browser.contexts().size());
    reporter.publishEntry("username", user.user().username());
    fail("Intentional session probe failure");
  }

  @AfterAll
  static void confirmsContextsClosed(Browser browser) {
    assertTrue(browser.contexts().isEmpty());
  }
}

/** Exercises validation before context creation when a user annotation is absent. */
@UiTest
@ProbeTarget
final class MissingSessionUserTarget {
  @Test
  void requiresUser(@Session UserSession user) {
    fail("The session parameter should be rejected");
  }

  @AfterEach
  void reportContexts(Browser browser, TestReporter reporter) {
    reporter.publishEntry("open-contexts", Integer.toString(browser.contexts().size()));
  }
}

/** Exercises cleanup of the user prepared before an invalid guest parameter is rejected. */
@UiTest
@ProbeTarget
final class UnexpectedSessionUserTarget {
  @Test
  @ExtendWith(UserTakenByIndex.class)
  void rejectsUserOnGuest(@Session @User GuestSession guest) {
    fail("The guest parameter should be rejected");
  }

  @AfterEach
  void reportContexts(Browser browser, TestReporter reporter) {
    reporter.publishEntry("open-contexts", Integer.toString(browser.contexts().size()));
  }
}

/** Exercises validation of an unsupported session parameter type. */
@UiTest
@ProbeTarget
final class UnsupportedSessionTypeTarget {
  @Test
  void rejectsUnsupportedType(@Session GuestSession guest, @Session String value) {
    fail("The unsupported parameter should be rejected before creating any extra context");
  }

  @AfterEach
  void reportContexts(Browser browser, TestReporter reporter) {
    reporter.publishEntry("open-contexts", Integer.toString(browser.contexts().size()));
  }
}

/** Declares an ambiguous primary page. */
@UiTest
@ProbeTarget
final class DuplicatePagesTarget {
  @Test
  void rejectsPages(Page first, Page second) {
    fail("Duplicate Page parameters should be rejected");
  }
}

/** Exercises class-level registration for a method without session parameters. */
@UiTest
@ProbeTarget
@ExtendWith(SessionExtension.class)
final class NoSessionTarget {
  @Test
  void keepsOnlyPrimaryContext(Browser browser, TestReporter reporter) {
    reporter.publishEntry("open-contexts", Integer.toString(browser.contexts().size()));
  }
}
