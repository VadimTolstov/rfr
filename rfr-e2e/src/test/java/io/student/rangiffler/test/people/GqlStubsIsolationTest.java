package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlFixture;
import io.student.rangiffler.network.GqlOperationName;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.network.HeldOperation;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.PeoplePage;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies that GetFriends stubs affect only the browser context that registered them. */
@UiTest
public final class GqlStubsIsolationTest {
  private static final String STUB_FRIEND = "gql_stub_friend";

  @Test
  @DisplayName("Стаб GetFriends основного контекста не меняет список друзей в дополнительной сессии")
  void mainStubStaysInMainContext(
      Page page, GqlStubs stubs, @User(friends = 1) TestUser alice,
      @Session(useStubs = true) @User(friends = 1) UserSession bob
  ) {
    stubs.shouldReturnBody(GqlFixture.FRIENDS_WITH_STUB_FRIEND);
    PeopleLogin.open(page, alice)
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(STUB_FRIEND));
    HeldOperation request = bob.stubs().orElseThrow().hold(GqlOperationName.GET_FRIENDS);
    PeoplePage people = bob.mainPage()
        .clickPeople()
        .activate()
        .clickFriendsTab();
    request.await(page);
    request.release();
    people.table().checkThatPeople(List.of(bob.user().friends().getFirst().username()));
  }

  @Test
  @DisplayName("Стаб GetFriends дополнительной сессии не меняет список друзей в основном контексте")
  void sessionStubStaysInSession(
      Page page, @User(friends = 1) TestUser alice,
      @Session(useStubs = true) @User(friends = 1) UserSession bob
  ) {
    bob.stubs().orElseThrow().shouldReturnBody(GqlFixture.FRIENDS_WITH_STUB_FRIEND);
    bob.mainPage()
        .clickPeople()
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(STUB_FRIEND));
    PeopleLogin.open(page, alice)
        .clickFriendsTab()
        .table()
        .checkThatPeople(List.of(alice.friends().getFirst().username()));
  }
}
