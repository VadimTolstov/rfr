package io.student.rangiffler.session.fixture;

import com.microsoft.playwright.BrowserContext;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.Optional;

/** Opens the public landing page in an owned context. */
public final class GuestSessionFixture implements SessionFixture<GuestSession> {
  private final BrowserContext context;
  private Optional<GuestSession> session = Optional.empty();

  public GuestSessionFixture(BrowserContext context) {
    this.context = context;
  }

  @Override
  public void create() {
    session = Optional.of(new GuestSession(new LandingPage(context.newPage()).open()));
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
