package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.GetByRoleOptions;
import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.options.AriaRole;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.PeopleAction;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Encapsulates the controls and relationship indicators inside a people row. */
final class PeopleRow {
  private final Locator row;

  PeopleRow(Locator row) {
    this.row = row;
  }

  void checkStatus(FriendStatus status) {
    assertThat(row).hasCount(1);
    for (PeopleAction button : status.buttons()) {
      assertThat(button(row, button)).hasCount(1);
    }
    assertThat(row.getByRole(AriaRole.BUTTON)).hasCount(status.buttons().size());
    assertThat(row.locator("div:has(> button)").getByText("Waiting...", new GetByTextOptions().setExact(true)))
        .hasCount(status.waiting() ? 1 : 0);
  }

  void click(PeopleAction button) {
    button(row, button).click();
  }

  static Locator button(Locator scope, PeopleAction button) {
    return scope.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(button.label()).setExact(true));
  }
}
