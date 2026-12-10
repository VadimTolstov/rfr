package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Checks the transient notification presented as an alert. */
public final class Snackbar {
  private final Page page;

  public Snackbar(Page page) {
    this.page = page;
  }

  @Step("Проверить уведомление «{message}»")
  public Snackbar checkThatMessageIsVisible(String message) {
    assertThat(page.getByRole(AriaRole.ALERT).getByText(message, new GetByTextOptions().setExact(true))).isVisible();
    return this;
  }

  @Override
  public String toString() {
    return "Snackbar{role=" + AriaRole.ALERT + '}';
  }
}
