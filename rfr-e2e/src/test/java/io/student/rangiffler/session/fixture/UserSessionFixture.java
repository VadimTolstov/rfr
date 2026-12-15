package io.student.rangiffler.session.fixture;

import com.microsoft.playwright.BrowserContext;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.MainPage;
import java.util.Optional;

/** Signs a prepared user in through the UI of an owned context. */
public final class UserSessionFixture implements SessionFixture<UserSession> {
  private final BrowserContext context;
  private final TestUser user;
  private final Optional<GqlStubs> stubs;
  private Optional<UserSession> session = Optional.empty();

  public UserSessionFixture(BrowserContext context, TestUser user) {
    this(context, user, Optional.empty());
  }

  public UserSessionFixture(BrowserContext context, TestUser user, Optional<GqlStubs> stubs) {
    this.stubs = stubs;
    this.context = context;
    this.user = user;
  }

  @Override
  public void create() {
    MainPage page = new LandingPage(context.newPage())
        .open()
        .clickLogin()
        .fillLoginForm(user.username(), user.password())
        .clickSignIn()
        .checkThatMainElementsVisible();
    session = Optional.of(new UserSession(user, page, stubs));
  }

  @Override
  public UserSession session() {
    return session.orElseThrow(() -> new IllegalStateException("Create the user session before requesting its main page"));
  }

  @Override
  public void close() {
    context.close();
  }
}
