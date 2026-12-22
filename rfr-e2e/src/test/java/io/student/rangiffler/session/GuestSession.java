package io.student.rangiffler.session;

import io.student.rangiffler.ui.page.LandingPage;

/** Supplies a guest's entry page in an isolated browser context. */
public record GuestSession(LandingPage landingPage) {
}
