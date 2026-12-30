package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.MyTravelsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static io.student.rangiffler.jupiter.annotation.Theme.Mode.DARK;
import static io.student.rangiffler.jupiter.annotation.Theme.Mode.LIGHT;

/** Checks photo and feed content separately from access to controls in the normal layout. */
@UiTest
@DisplayName("My Travels: содержимое и компоновка ленты")
final class MyTravelsVisualTest {
  @ParameterizedTest
  @EnumSource(value = MockPhoto.class, names = {"AMSTERDAM", "PARIS", "SAINT_PETERSBURG", "NEW_YORK"})
  @DisplayName("Карточка целиком помещается на экране и её меню открывается без скрытия шапки и Add photo")
  void photoActionsOpenInFeedLayout(MockPhoto photo, Page page, @User TestUser user) {
    MyTravelsPage travels = TravelsLogin.open(page, user);
    travels.card(photo.description())
        .scrollIntoView()
        .checkThatFitsViewport()
        .openOwnerMenu();
    travels.checkThatPhotoMenuOpened();
  }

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
    @DisplayName("Содержимое ленты своих фото без шапки и Add photo совпадает с эталоном")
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
    @DisplayName("Содержимое ленты своих фото без шапки и Add photo совпадает с эталоном")
    void feedMatchesBaseline(Page page, @User TestUser user) {
      steps.checkFeed(page, user);
    }
  }
}
