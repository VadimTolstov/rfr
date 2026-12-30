package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Theme;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlStubs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.jupiter.annotation.Theme.Mode.DARK;
import static io.student.rangiffler.jupiter.annotation.Theme.Mode.LIGHT;

/** Checks the profile form across themes and viewport sizes. */
@UiTest
@DisplayName("Профиль пользователя")
final class ProfileVisualTest {
  /** Covers the light profile theme. */
  @Nested
  @Theme(LIGHT)
  @DisplayName("Светлая тема")
  final class Light {
    private final ProfileVisualSteps steps = new ProfileVisualSteps(LIGHT);

    @Test
    @DisplayName("Форма профиля совпадает с эталоном")
    void profileMatchesBaseline(Page page, GqlStubs stubs, @User TestUser user) {
      steps.checkProfile(page, stubs, user);
    }
  }

  /** Covers the dark profile theme. */
  @Nested
  @Theme(DARK)
  @DisplayName("Тёмная тема")
  final class Dark {
    private final ProfileVisualSteps steps = new ProfileVisualSteps(DARK);

    @Test
    @DisplayName("Форма профиля совпадает с эталоном")
    void profileMatchesBaseline(Page page, GqlStubs stubs, @User TestUser user) {
      steps.checkProfile(page, stubs, user);
    }
  }
}
