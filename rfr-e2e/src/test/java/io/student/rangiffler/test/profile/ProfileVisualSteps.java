package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.network.GqlOperationName;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.LandingPage;

/** Keeps the visible username stable while signing in with an isolated account. */
final class ProfileVisualSteps {
  private final Theme.Mode theme;

  ProfileVisualSteps(Theme.Mode theme) {
    this.theme = theme;
  }

  void checkProfile(Page page, GqlStubs stubs, TestUser user) {
    String username = "travel_reader";
    // LandingPage also requests GetUser before authentication, without a profile to patch.
    var login = new LandingPage(page).open().clickLogin();
    stubs.shouldPatchBody(GqlOperationName.GET_USER, "$.data.user.username", username);
    login.loginAs(user.username(), user.password())
      .clickProfile()
      .checkThatUsername(username)
      .checkThatLocation("Russian Federation")
      .checkThatScreenshot("profile-" + theme);
  }
}
