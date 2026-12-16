package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.domain.Notification;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Checks the transient notification presented as an alert. */
public final class Snackbar {
  private final Page page;

  public Snackbar(Page page) {
    this.page = page;
  }

  @Step("Проверить уведомление «{message}»")
  public Snackbar checkThatShown(Notification message) {
    checkMessage(message.text());
    return this;
  }

  @Step("Проверить уведомление с текстом сервера: {text}")
  public Snackbar checkThatShown(String text) {
    checkMessage(text);
    return this;
  }

  private void checkMessage(String text) {
    assertThat(page.getByRole(AriaRole.ALERT).getByText(text, new GetByTextOptions().setExact(true))).isVisible();
  }

  @Override
  public String toString() {
    return "Snackbar{role=" + AriaRole.ALERT + '}';
  }
}
