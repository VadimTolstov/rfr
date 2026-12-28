package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.PeopleTab;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UiTest
public final class IncomeInvitationsTabTest {
  @Test
  @DisplayName("Открытая панель People получает имя выбранной вкладки")
  void tabsNameOpenPanel(Page page, @User TestUser user) {
    PeopleLogin.open(page, user)
      .checkThatTabsAriaSnapshot(PeopleTab.FRIENDS)
      .clickAllPeopleTab()
      .checkThatTabsAriaSnapshot(PeopleTab.ALL_PEOPLE)
      .clickOutcomeInvitationsTab()
      .checkThatTabsAriaSnapshot(PeopleTab.OUTCOME_INVITATIONS)
      .clickIncomeInvitationsTab()
      .checkThatTabsAriaSnapshot(PeopleTab.INCOME_INVITATIONS);
  }

  @Test
  @DisplayName("Во вкладке входящих заявок показана только ожидающая заявка с кнопками принятия и отклонения")
  void shouldShowOnlyIncomeInvitationWithActions(
      @User(friends = 1, incomeInvitations = 1, outcomeInvitations = 1) TestUser user, Page page
  ) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationsCount(1)
        .checkThatIncomeInvitationIsDisplayed(user.incomeInvitations().getFirst().username());
  }

  @Test
  @DisplayName("Пустая вкладка входящих заявок показывает пустое состояние")
  void shouldShowEmptyState(@User TestUser user, Page page) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationsAreEmpty();
  }

  @Test
  @DisplayName("Строка отправителя приглашения совпадает с ARIA-снимком")
  void inviterRowMatchesAriaSnapshot(Page page, @User(incomeInvitations = 1) TestUser user) {
    PeopleLogin.open(page, user)
        .clickIncomeInvitationsTab()
        .table()
        .row(user.incomeInvitations().getFirst().username())
        .checkThatAriaSnapshot("Russian Federation", FriendStatus.INVITATION_RECEIVED);
  }
}
