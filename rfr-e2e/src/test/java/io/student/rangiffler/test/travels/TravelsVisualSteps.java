package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;

/** Shares the photo and feed screenshot scenarios between theme-specific tests. */
final class TravelsVisualSteps {
  private final Theme.Mode theme;

  TravelsVisualSteps(Theme.Mode theme) {
    this.theme = theme;
  }

  void checkCard(Page page, TestUser user) {
    TravelsLogin.open(page, user)
      .card(MockPhoto.AMSTERDAM.description())
      .checkThatScreenshot("travels-card-paris-" + theme);
  }

  void checkFeed(Page page, TestUser user) {
    TravelsLogin.open(page, user)
      .checkThatCardCount(4)
      .checkThatCardsScreenshot("travels-feed-only-mine-" + theme);
  }
}
