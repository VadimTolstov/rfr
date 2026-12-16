package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.PeoplePage;

/** Opens People after signing in through the browser. */
final class PeopleLogin {
  static PeoplePage open(Page page, TestUser user) {
    return new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople();
  }
}
