package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.jupiter.annotation.Theme.Mode.DARK;
import static io.student.rangiffler.jupiter.annotation.Theme.Mode.LIGHT;

/** Checks the appearance of an individual photo and the whole mock feed. */
@UiTest
@DisplayName("My Travels: скриншоты mock-ленты")
final class MyTravelsVisualTest {
  /** Checks MyTravels in the light theme. */
  @Nested
  @Theme(LIGHT)
  @DisplayName("Светлая тема")
  final class Light {
    private final TravelsVisualSteps steps = new TravelsVisualSteps(LIGHT);

    @Test
    @DisplayName("Карточка фото совпадает с эталоном")
    void cardMatchesBaseline(Page page, @User TestUser user) {
      steps.checkCard(page, user);
    }

    @Test
    @DisplayName("Лента своих фото совпадает с эталоном")
    void feedMatchesBaseline(Page page, @User TestUser user) {
      steps.checkFeed(page, user);
    }
  }

  /** Checks MyTravels in the dark theme. */
  @Nested
  @Theme(DARK)
  @DisplayName("Тёмная тема")
  final class Dark {
    private final TravelsVisualSteps steps = new TravelsVisualSteps(DARK);

    @Test
    @DisplayName("Карточка фото совпадает с эталоном")
    void cardMatchesBaseline(Page page, @User TestUser user) {
      steps.checkCard(page, user);
    }

    @Test
    @DisplayName("Лента своих фото совпадает с эталоном")
    void feedMatchesBaseline(Page page, @User TestUser user) {
      steps.checkFeed(page, user);
    }
  }
}
