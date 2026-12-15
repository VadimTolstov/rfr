package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.network.HeldOperation;
import io.student.rangiffler.ui.page.LoginPage;
import io.student.rangiffler.ui.page.PeoplePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the loading state of the All People table. */
@UiTest
public final class AllPeopleTabTest {
  @Test
  @DisplayName("Индикатор на вкладке All People виден до получения ответа и исчезает после загрузки")
  void shouldShowLoaderUntilPeopleArrive(@User TestUser user, Page page, GqlStubs stubs) {
    HeldOperation request = stubs.hold("GetPeople");
    PeoplePage people = new LoginPage(page)
        .open()
        .clickLogin()
        .loginAs(user.username(), user.password())
        .clickPeople()
        .clickAllPeopleTab();
    request.await(page);
    people.checkThatLoaderIsVisible();
    request.release();
    people.checkThatLoaderIsHidden();
  }
}
