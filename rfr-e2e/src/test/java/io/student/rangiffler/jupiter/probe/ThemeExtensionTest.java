package io.student.rangiffler.jupiter.probe;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.student.rangiffler.jupiter.annotation.ProbeTarget;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.platform.engine.reporting.ReportEntry;

import static io.student.rangiffler.jupiter.annotation.Theme.Mode.DARK;
import static io.student.rangiffler.jupiter.annotation.Theme.Mode.LIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies the rendered guest page across Jupiter theme scopes. */
@Tag("ui")
public final class ThemeExtensionTest {
  private static final Map<String, String> NIGHT = Map.of("theme", "dark", "background", "rgb(15, 21, 19)");
  private static final Map<String, String> DAY = Map.of("theme", "light", "background", "rgb(244, 246, 245)");
  private final BrowserProbe probe = new BrowserProbe();

  @Test
  @DisplayName("Тёмная тема метода применяется при открытии страницы")
  void darkThemeOnMethodRendersDarkPage() throws Exception {
    assertEquals(NIGHT, appearance(MethodThemeTarget.class));
  }

  @Test
  @DisplayName("Тема метода имеет приоритет над темой класса")
  void methodThemeOverridesClassTheme() throws Exception {
    assertEquals(DAY, appearance(OverriddenThemeTarget.class));
  }

  @Test
  @DisplayName("Без аннотации страница открывается в светлой теме")
  void pageWithoutThemeIsLight() throws Exception {
    assertEquals(DAY, appearance(DefaultThemeTarget.class));
  }

  @Test
  @DisplayName("Вложенный тест наследует тему внешнего класса")
  void outerClassThemeReachesNestedClass() throws Exception {
    assertEquals(NIGHT, appearance(EnclosingThemeTarget.class));
  }

  @Test
  @DisplayName("Гостевая сессия использует тему теста")
  void themeReachesSessionContext() throws Exception {
    assertEquals(NIGHT, appearance(SessionThemeTarget.class));
  }

  @Test
  @DisplayName("Новая страница основного контекста получает тёмную тему и цветовую схему")
  void themeReachesNewPageInMainContext() throws Exception {
    assertEquals(Map.of("theme", "dark", "background", "rgb(15, 21, 19)", "prefersDark", "true"),
      appearance(NewPageThemeTarget.class));
  }

  @Test
  @DisplayName("Тема гостевой сессии не открывает страницу в основном контексте")
  void sessionOnlyTestDoesNotOpenMainPage() throws Exception {
    assertEquals(Map.of("theme", "dark", "primary", "0", "total", "1", "contexts", "2"),
      appearance(SessionOnlyThemeTarget.class));
  }

  private Map<String, String> appearance(Class<?> target) throws Exception {
    var results = probe.run(target);
    results.testEvents().assertStatistics(statistics -> statistics.started(1).succeeded(1));
    var entries = results.testEvents().reportingEntryPublished().list().stream()
      .map(event -> event.getRequiredPayload(ReportEntry.class).getKeyValuePairs())
      .filter(entry -> entry.containsKey("theme"))
      .toList();
    assertEquals(1, entries.size(), target.getSimpleName());
    return entries.getFirst();
  }
}

/** Тёмная тема метода применяется при открытии страницы. */
@ProbeTarget
@UiTest
final class MethodThemeTarget {
  @Test
  @Theme(DARK)
  void reportTheme(Page page, TestReporter reporter) {
    reporter.publishEntry(new LandingPage(page).open().theme());
  }
}

/** Тема метода имеет приоритет над темой класса. */
@ProbeTarget
@UiTest
@Theme(DARK)
final class OverriddenThemeTarget {
  @Test
  @Theme(LIGHT)
  void reportTheme(Page page, TestReporter reporter) {
    reporter.publishEntry(new LandingPage(page).open().theme());
  }
}

/** Без аннотации страница открывается в светлой теме. */
@ProbeTarget
@UiTest
final class DefaultThemeTarget {
  @Test
  void reportTheme(Page page, TestReporter reporter) {
    reporter.publishEntry(new LandingPage(page).open().theme());
  }
}

/** Вложенный тест наследует тему внешнего класса. */
@ProbeTarget
@UiTest
@Theme(DARK)
final class EnclosingThemeTarget {
  /** Exercises theme lookup from the enclosing test class. */
  @Nested
  final class Guest {
    @Test
    void reportTheme(Page page, TestReporter reporter) {
      reporter.publishEntry(new LandingPage(page).open().theme());
    }
  }
}

/** Гостевая сессия использует тему теста. */
@ProbeTarget
@UiTest
final class SessionThemeTarget {
  @Test
  @Theme(DARK)
  void reportTheme(@Session GuestSession guest, TestReporter reporter) {
    reporter.publishEntry(guest.landingPage().theme());
  }
}

/** Observes a page created by the scenario after Jupiter supplied the first page. */
@ProbeTarget
@UiTest
final class NewPageThemeTarget {
  @Test
  @Theme(DARK)
  void reportTheme(Page page, TestReporter reporter) {
    try (Page extra = page.context().newPage()) {
      var appearance = new LandingPage(extra).open().theme();
      reporter.publishEntry(Map.of(
        "theme", appearance.get("theme"),
        "background", appearance.get("background"),
        "prefersDark", extra.evaluate("matchMedia('(prefers-color-scheme: dark)').matches").toString()
      ));
    }
  }
}

/** Observes the allocation of pages without requesting the primary page. */
@ProbeTarget
@UiTest
final class SessionOnlyThemeTarget {
  @Test
  @Theme(DARK)
  void reportTheme(@Session GuestSession guest, BrowserContext primary, Browser browser, TestReporter reporter) {
    reporter.publishEntry(Map.of(
      "theme", guest.landingPage().theme().get("theme"),
      "primary", Integer.toString(primary.pages().size()),
      "total", Integer.toString(browser.contexts().stream().mapToInt(context -> context.pages().size()).sum()),
      "contexts", Integer.toString(browser.contexts().size())
    ));
  }
}
