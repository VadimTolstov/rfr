package io.student.rangiffler.session;

import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.LandingPage;
import java.util.Optional;

/** Supplies a guest's entry page in an isolated browser context. */
public record GuestSession(LandingPage landingPage, Optional<GqlStubs> stubs) {
  public GuestSession(LandingPage landingPage) {
    this(landingPage, Optional.empty());
  }
}
