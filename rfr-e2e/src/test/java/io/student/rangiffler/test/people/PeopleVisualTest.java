package io.student.rangiffler.test.people;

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

/** Checks the friends table and compact list across themes. */
@UiTest
@DisplayName("People: скриншоты списка друзей")
final class PeopleVisualTest {
  /** Checks People in the light theme. */
  @Nested
  @Theme(LIGHT)
  @DisplayName("Светлая тема")
  final class Light {
    private final PeopleVisualSteps steps = new PeopleVisualSteps(LIGHT);

    @Test
    @DisplayName("Список друзей совпадает с эталоном")
    void friendsMatchBaseline(Page page, GqlStubs stubs, @User TestUser user) {
      steps.checkFriends(page, stubs, user);
    }
  }

  /** Checks People in the dark theme. */
  @Nested
  @Theme(DARK)
  @DisplayName("Тёмная тема")
  final class Dark {
    private final PeopleVisualSteps steps = new PeopleVisualSteps(DARK);

    @Test
    @DisplayName("Список друзей совпадает с эталоном")
    void friendsMatchBaseline(Page page, GqlStubs stubs, @User TestUser user) {
      steps.checkFriends(page, stubs, user);
    }
  }
}
