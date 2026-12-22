package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies logout isolation between two browser contexts for the same account. */
@UiTest
public final class LogoutIsolationTest {
  @Test
  @DisplayName("Выход из аккаунта не завершает сессию того же пользователя в другом контексте")
  void logoutKeepsOtherContextSignedIn(Page page, @Session @User(friends = 1) UserSession bob) {
    TestUser user = bob.user();
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickLogout()
        .checkThatLoginAvailable();
    TestUser friend = user.friends().getFirst();
    bob.mainPage()
        .clickPeople()
        .clickFriendsTab()
        .checkThatPeople(List.of(friend.username()))
        .checkThatFriendIsDisplayed(friend.username());
  }
}
