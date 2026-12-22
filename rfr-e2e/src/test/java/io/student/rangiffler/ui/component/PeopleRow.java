package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.GetByRoleOptions;
import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.PeopleAction;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/** Encapsulates the controls and relationship indicators inside a people row. */
public final class PeopleRow {
  private final Locator row;
  private final String username;

  PeopleRow(Locator row, String username) {
    this.username = username;
    this.row = row;
  }

  void checkThatStatus(FriendStatus status) {
    Stream<Executable> buttons = status.buttons().stream()
      .map(button -> () -> assertThat(button(row, button)).hasCount(1));
    Stream<Executable> checks = Stream.of(
      () -> assertThat(row).hasCount(1),
      () -> assertThat(row.getByRole(AriaRole.BUTTON)).hasCount(status.buttons().size()),
      () -> assertThat(row.locator("div:has(> button)").getByText("Waiting...", new GetByTextOptions().setExact(true)))
        .hasCount(status.waiting() ? 1 : 0)
    );
    assertAll("Строка пользователя " + username + " не соответствует статусу " + status,
      Stream.concat(checks, buttons)
    );
  }

  @Step("Нажать Cancel у пользователя {this.username}")
  public PeopleRow clickCancel() {
    click(PeopleAction.CANCEL);
    return this;
  }

  void click(PeopleAction button) {
    button(row, button).click();
  }

  static Locator button(Locator scope, PeopleAction button) {
    return scope.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(button.label()).setExact(true));
  }
}
