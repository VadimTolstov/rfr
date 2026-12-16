package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.Notification;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlErrorType;
import io.student.rangiffler.network.GqlOperationName;
import io.student.rangiffler.network.GqlStubs;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies invitation error messages and the recipient's row after a failed Add action. */
@UiTest
public final class FriendshipActionErrorTest {
  @Test
  @DisplayName("При BAD_REQUEST во время отправки заявки отображается сообщение сервера")
  void badRequestShowsServerText(Page page, GqlStubs stubs, @User TestUser erin, @User TestUser frank) {
    String message = "Invitation to " + frank.username() + " refused " + UUID.randomUUID();
    stubs.error(GqlOperationName.FRIENDSHIP_ACTION, GqlErrorType.BAD_REQUEST, message);
    PeopleLogin.open(page, erin)
        .sendInvitationTo(frank.username())
        .checkThatNotification(message)
        .checkStatus(frank.username(), FriendStatus.NOT_FRIEND);
  }

  @Test
  @DisplayName("При INTERNAL_ERROR во время отправки заявки отображается общее сообщение интерфейса")
  void internalErrorShowsFrontText(Page page, GqlStubs stubs, @User TestUser grace, @User TestUser heidi) {
    stubs.error(GqlOperationName.FRIENDSHIP_ACTION, GqlErrorType.INTERNAL_ERROR, "Internal failure " + UUID.randomUUID());
    PeopleLogin.open(page, grace)
        .sendInvitationTo(heidi.username())
        .checkThatNotification(Notification.INVITATION_NOT_SENT)
        .checkStatus(heidi.username(), FriendStatus.NOT_FRIEND);
  }
}
