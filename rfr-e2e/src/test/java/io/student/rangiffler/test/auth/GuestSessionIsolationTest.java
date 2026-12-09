package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies that signing in leaves a separate browser context anonymous. */
@UiTest
public final class GuestSessionIsolationTest {
  @Test
  @DisplayName("Вход в основном контексте сохраняет гостевое состояние во втором")
  void loginKeepsOtherContextAnonymous(Page page, @User TestUser user, @Session GuestSession guest) {
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .checkThatMainElementsVisible();
    guest.landingPage()
        .open()
        .checkThatLoginAvailable();
  }
}
