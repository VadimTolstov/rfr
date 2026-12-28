package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.GetByRoleOptions;
import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.PeopleAction;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/** Encapsulates the controls and relationship indicators inside a people row. */
public final class PeopleRow {
  private static final int TABLE_WIDTH = 900;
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

  @Step("Проверить ARIA-снимок строки пользователя {this.username} без имени и фамилии: страна {country}, статус {status}")
  public PeopleRow checkThatAriaSnapshot(String country, FriendStatus status) {
    return checkThatAriaSnapshot("---", "---", country, status);
  }

  @Step("Проверить ARIA-снимок строки пользователя {this.username}: имя {firstname}, фамилия {surname}, страна {country}, статус {status}")
  public PeopleRow checkThatAriaSnapshot(String firstname, String surname, String country, FriendStatus status) {
    List<String> buttons = status.buttons().stream().map(PeopleAction::label).toList();
    String actions = status.labels()
        .map(label -> buttons.contains(label) ? "- button \"" + label + "\"" : "- text: " + label)
        .collect(Collectors.joining("\n"));
    if (TestConfig.screenWidth() < TABLE_WIDTH) {
      String name = Stream.of(firstname, surname)
          .filter(part -> !part.equals("---") && !part.isBlank())
          .collect(Collectors.joining(" "));
      assertThat(row).matchesAriaSnapshot("""
          - listitem:
            - /children: deep-equal
            - paragraph: %s
            - paragraph: "%s"
            - paragraph: %s
          %s""".formatted(username, name.isEmpty() ? "---" : name, country, actions.indent(2)));
      return this;
    }
    assertThat(row).matchesAriaSnapshot("""
        - row "%1$s %2$s %3$s %4$s %5$s":
          - /children: deep-equal
          - cell
          - rowheader "%1$s"
          - cell "%2$s"
          - cell "%3$s"
          - cell "%4$s"
          - cell "%5$s":
        %6$s""".formatted(username, firstname, surname, country,
        status.labels().collect(Collectors.joining(" ")), actions.indent(4)));
    return this;
  }
}
