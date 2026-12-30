package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.ui.page.LandingPage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Represents navigation and session controls in the authenticated header. */
public final class HeaderComponent {
  private static final String LOGOUT = "Logout";
  private final Page page;

  public HeaderComponent(Page page) {
    this.page = page;
  }

  private Locator button(String name) {
    return page.getByRole(AriaRole.BANNER)
      .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(name).setExact(true));
  }

  @Step("Развернуть боковое меню с клавиатуры")
  public HeaderComponent openDrawer() {
    button("open drawer").press("Enter");
    return this;
  }

  @Step("Переключить тему с клавиатуры")
  public HeaderComponent toggleTheme() {
    button("Toggle dark mode").press("Enter");
    return this;
  }

  @Step("Проверить состояние бокового меню, раскрыто — {expanded}")
  public HeaderComponent checkThatDrawerAriaSnapshot(boolean expanded) {
    String name = expanded ? "close drawer" : "open drawer";
    assertThat(button(name)).matchesAriaSnapshot("""
      - button "%s" [expanded=%b]:
        - /children: deep-equal
      """.formatted(name, expanded));
    return this;
  }

  @Step("Проверить состояние переключателя темы, тёмная тема — {dark}")
  public HeaderComponent checkThatThemeAriaSnapshot(boolean dark) {
    assertThat(button("Toggle dark mode")).matchesAriaSnapshot("""
      - button "Toggle dark mode" [pressed=%b]:
        - /children: deep-equal
      """.formatted(dark));
    return this;
  }

  @Step("Нажать Logout")
  public LandingPage clickLogout() {
    button(LOGOUT).click();
    return new LandingPage(page);
  }
}
