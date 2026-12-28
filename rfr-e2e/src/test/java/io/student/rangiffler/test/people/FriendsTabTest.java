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
public final class FriendsTabTest {
  @Test
  @DisplayName("Во вкладке друзей показана только существующая дружба с кнопкой удаления")
  void shouldShowOnlyFriendWithRemoveAction(
      @User(friends = 1, incomeInvitations = 1, outcomeInvitations = 1) TestUser user, Page page
  ) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsCount(1)
        .checkThatFriendIsDisplayed(user.friends().getFirst().username());
  }

  @Test
  @DisplayName("Пустая вкладка друзей показывает пустое состояние")
  void shouldShowEmptyState(@User TestUser user, Page page) {
    new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }

  @Test
  @DisplayName("Строка друга совпадает с ARIA-снимком")
  void friendRowMatchesAriaSnapshot(Page page, @User(friends = 1) TestUser user) {
    PeopleLogin.open(page, user)
        .table()
        .row(user.friends().getFirst().username())
        .checkThatAriaSnapshot("Russian Federation", FriendStatus.FRIEND);
  }
}
