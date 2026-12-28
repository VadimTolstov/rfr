package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UiTest
public final class OutcomeInvitationsTabTest {
  @Test
  @DisplayName("Во вкладке исходящих заявок показана только ожидающая заявка с кнопкой отмены")
  void shouldShowOnlyOutcomeInvitationWithCancelAction(
      @User(friends = 1, incomeInvitations = 1, outcomeInvitations = 1) TestUser user, Page page
  ) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(user.outcomeInvitations().getFirst().username());
  }

  @Test
  @DisplayName("Пустая вкладка исходящих заявок показывает пустое состояние")
  void shouldShowEmptyState(@User TestUser user, Page page) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty();
  }

  @Test
  @DisplayName("Строка приглашённого совпадает с ARIA-снимком")
  void inviteeRowMatchesAriaSnapshot(Page page, @User(outcomeInvitations = 1) TestUser user) {
    PeopleLogin.open(page, user)
        .clickOutcomeInvitationsTab()
        .table()
        .row(user.outcomeInvitations().getFirst().username())
        .checkThatAriaSnapshot("Russian Federation", FriendStatus.INVITATION_SENT);
  }
}
