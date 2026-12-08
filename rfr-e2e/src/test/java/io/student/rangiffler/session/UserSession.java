package io.student.rangiffler.session;

import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.ui.page.MainPage;

/** Supplies the prepared account and entry page of an authenticated browser session. */
public record UserSession(TestUser user, MainPage mainPage) {
}
