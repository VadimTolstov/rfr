package io.student.rangiffler.session;

import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.MainPage;
import java.util.Optional;

/** Supplies the prepared account and entry page of an authenticated browser session. */
public record UserSession(TestUser user, MainPage mainPage, Optional<GqlStubs> stubs) {
  public UserSession(TestUser user, MainPage mainPage) {
    this(user, mainPage, Optional.empty());
  }
}
