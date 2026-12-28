package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.GetByTextOptions;
import io.qameta.allure.Step;
import java.util.List;
import java.util.Set;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Encapsulates the controls and relationship indicators inside a people row. */
public final class PeopleRow {
  private final Locator row;
  private final String username;

  PeopleRow(Locator row, String username) {
    this.row = row;
    this.username = username;
  }

  @Step("Нажать Cancel у пользователя {this.username}")
  public PeopleRow clickCancel() {
    click(PeopleAction.CANCEL);
    return this;
  }

  void checkFriend() {
    checkRelationship(Set.of(PeopleAction.REMOVE), 0);
  }

  void checkIncomeInvitation() {
    checkRelationship(Set.of(PeopleAction.ACCEPT, PeopleAction.DECLINE), 0);
  }

  void checkOutcomeInvitation() {
    checkRelationship(Set.of(PeopleAction.CANCEL), 1);
  }

  void click(PeopleAction action) {
    action.button(row).click();
  }

  void checkInvitationSent() {
    assertThat(PeopleAction.CANCEL.button(row)).hasCount(1);
  }

  private void checkRelationship(Set<PeopleAction> actions, int waiting) {
    for (PeopleAction action : List.of(PeopleAction.REMOVE, PeopleAction.ACCEPT, PeopleAction.DECLINE, PeopleAction.CANCEL)) {
      assertThat(action.button(row)).hasCount(actions.contains(action) ? 1 : 0);
    }
    assertThat(row.getByText("Waiting...", new GetByTextOptions().setExact(true))).hasCount(waiting);
  }
}
