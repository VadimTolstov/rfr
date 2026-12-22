package io.student.rangiffler.ui.flow;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.PeoplePage;

/** Opens People through the public sign-in flow. */
public final class PeopleLogin {
  private final Page page;

  public PeopleLogin(Page page) {
    this.page = page;
  }

  public PeoplePage open(TestUser user) {
    return new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople();
  }
}
