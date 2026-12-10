package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.ui.page.LandingPage;

/** Encapsulates the authenticated header's logout action. */
public final class HeaderComponent {
  private static final String LOGOUT = "Logout";
  private final Page page;

  public HeaderComponent(Page page) {
    this.page = page;
  }

  @Step("Нажать Logout")
  public LandingPage clickLogout() {
    page.getByRole(AriaRole.BANNER)
        .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(LOGOUT).setExact(true))
        .click();
    return new LandingPage(page);
  }

  @Override
  public String toString() {
    return "HeaderComponent{scope=" + AriaRole.BANNER
      + ", logout=" + LOGOUT
      + '}';
  }
}
