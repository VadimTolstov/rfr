package io.student.rangiffler.session.fixture;

import com.microsoft.playwright.BrowserContext;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.Optional;

/** Opens the public landing page in an owned context. */
public final class GuestSessionFixture implements SessionFixture<GuestSession> {
  private final BrowserContext context;
  private final Optional<GqlStubs> stubs;
  private Optional<GuestSession> session = Optional.empty();

  public GuestSessionFixture(BrowserContext context) {
    this(context, Optional.empty());
  }

  public GuestSessionFixture(BrowserContext context, Optional<GqlStubs> stubs) {
    this.stubs = stubs;
    this.context = context;
  }

  @Override
  public void create() {
    session = Optional.of(new GuestSession(new LandingPage(context.newPage()).open(), stubs));
  }

  @Override
  public GuestSession session() {
    return session.orElseThrow(() -> new IllegalStateException("Create the guest session before requesting its landing page"));
  }

  @Override
  public void close() {
    context.close();
  }
}
