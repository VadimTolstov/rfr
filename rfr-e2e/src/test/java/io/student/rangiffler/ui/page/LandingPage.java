package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Represents the public Rangiffler entry page before sign-in. */
public final class LandingPage {
  public static final String URL = TestConfig.frontUrl() + "/";

  private final Page page;

  public LandingPage(Page page) {
    this.page = page;
  }

  @Step("Открыть публичную страницу Rangiffler")
  public LandingPage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Переключиться на окно входа")
  public LandingPage activate() {
    page.bringToFront();
    return this;
  }

  @Step("Перейти на страницу авторизации")
  public LoginPage clickLogin() {
    loginButton().click();
    return new LoginPage(page);
  }

  @Step("Проверить, что на публичной странице доступен вход")
  public LandingPage checkThatLoginIsVisible() {
    assertThat(loginButton()).isVisible();
    return this;
  }

  private Locator loginButton() {
    return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login").setExact(true));
  }
}
