package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.network.GqlFixture;
import io.student.rangiffler.network.GqlStubs;
import java.util.List;

/** Shares the friends screenshot scenario between theme-specific tests. */
final class PeopleVisualSteps {
  private final Theme.Mode theme;

  PeopleVisualSteps(Theme.Mode theme) {
    this.theme = theme;
  }

  void checkFriends(Page page, GqlStubs stubs, TestUser user) {
    stubs.shouldReturnBody(GqlFixture.FRIENDS_WITH_STUB_FRIEND);
    PeopleLogin.open(page, user)
      .clickFriendsTab()
      .table()
      .checkThatPeople(List.of("gql_stub_friend"))
      .checkThatScreenshot("people-friends-" + theme);
  }
}
