package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import java.util.Map;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/** Represents the public Rangiffler entry page before sign-in. */
public final class LandingPage {
  public static final String URL = TestConfig.frontUrl() + "/";

  private static final String REGISTER = "Register";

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

  @Step("Проверить, что гостю доступны вход и регистрация")
  public LandingPage checkThatLoginAvailable() {
    assertAll("На публичной странице Rangiffler недоступен вход или регистрация",
      () -> assertThat(loginButton()).isVisible(),
      () -> assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(REGISTER).setExact(true)))
        .isVisible()
    );
    return this;
  }

  @Step("Прочитать тему и цвет фона публичной страницы")
  public Map<String, String> theme() {
    loginButton().waitFor();
    return Map.of(
      "theme", page.evaluate("document.documentElement.className").toString(),
      "background", page.evaluate("getComputedStyle(document.body).backgroundColor").toString()
    );
  }

  private Locator loginButton() {
    return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(AuthLabel.LOGIN.text()).setExact(true));
  }
}
