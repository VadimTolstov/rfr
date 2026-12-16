package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies that GetFriends stubs affect only the browser context that registered them. */
@UiTest
public final class GqlStubsIsolationTest {
  private static final String RESPONSE = "gql/get-friends-with-stub-friend.json";
  private static final String FRIEND = "gql_stub_friend";

  @Test
  @DisplayName("Стаб GetFriends основного контекста не меняет список друзей в дополнительной сессии")
  void mainStubStaysInMainContext(
      Page page, GqlStubs stubs, @User(friends = 1) TestUser alice,
      @Session(useStubs = true) @User(friends = 1) UserSession bob
  ) {
    stubs.shouldReturnBody("GetFriends", RESPONSE);
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(alice.username(), alice.password())
        .clickPeople()
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(FRIEND));
    bob.mainPage()
        .clickPeople()
        .activate()
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(bob.user().friends().getFirst().username()));
  }

  @Test
  @DisplayName("Стаб GetFriends дополнительной сессии не меняет список друзей в основном контексте")
  void sessionStubStaysInSession(
      Page page, @User(friends = 1) TestUser alice,
      @Session(useStubs = true) @User(friends = 1) UserSession bob
  ) {
    bob.stubs().orElseThrow().shouldReturnBody("GetFriends", RESPONSE);
    bob.mainPage()
        .clickPeople()
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(FRIEND));
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(alice.username(), alice.password())
        .clickPeople()
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(alice.friends().getFirst().username()));
  }
}
