package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.Notification;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.session.UserSession;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies friendship changes on the observer's first visit to People. */
@UiTest
public final class FriendshipActionsTest {
  @Test
  @DisplayName("Получатель видит входящую заявку, отправленную из другой сессии")
  void recipientSeesInvitation(Page page, @Session @User UserSession sender, @User TestUser recipient) {
    String username = recipient.username();
    sender.mainPage()
        .clickPeople()
        .clickAllPeopleTab()
        .searchPeople(username)
        .checkStatus(username, FriendStatus.NOT_FRIEND)
        .clickAddUser(username)
        .checkThatNotification(Notification.INVITATION_SENT)
        .checkStatus(username, FriendStatus.INVITATION_SENT)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(username);
    PeopleLogin.open(page, recipient)
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.user().username());
  }

  @Test
  @DisplayName("После принятия заявки оба пользователя видят друг друга в друзьях")
  void shouldAcceptInvitation(Page page, @Session @User(incomeInvitations = 1) UserSession recipient) {
    TestUser sender = recipient.user().incomeInvitations().getFirst();
    recipient.mainPage()
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username())
        .clickAccept(sender.username())
        .checkThatNotification(Notification.INVITATION_ACCEPTED)
        .checkThatIncomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(sender.username());
    PeopleLogin.open(page, sender)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(recipient.user().username());
  }

  @Test
  @DisplayName("После отклонения заявка исчезает у получателя и отправителя")
  void shouldDeclineInvitation(Page page, @Session @User(incomeInvitations = 1) UserSession recipient) {
    TestUser sender = recipient.user().incomeInvitations().getFirst();
    recipient.mainPage()
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username())
        .clickDecline(sender.username())
        .checkThatNotification(Notification.INVITATION_DECLINED)
        .checkThatIncomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
    PeopleLogin.open(page, sender)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }

  @Test
  @DisplayName("После отмены заявка исчезает из входящих у адресата")
  void cancelledInvitationLeavesAddressee(Page page, @Session @User(outcomeInvitations = 1) UserSession alice) {
    TestUser addressee = alice.user().outcomeInvitations().getFirst();
    alice.mainPage()
        .clickPeople()
        .clickOutcomeInvitationsTab()
        .clickCancel(addressee.username())
        .checkThatNotification(Notification.INVITATION_CANCELLED);
    PeopleLogin.open(page, addressee)
        .clickIncomeInvitationsTab()
        .checkThatPeople(List.of());
  }

  @Test
  @DisplayName("После удаления отправителем дружба исчезает у обоих пользователей")
  void shouldRemoveFriendAsRequester(Page page, @Session @User(friends = 1) UserSession requester) {
    TestUser addressee = requester.user().friends().getFirst();
    requester.mainPage()
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(addressee.username())
        .clickRemove(addressee.username())
        .checkThatNotification(Notification.FRIEND_DELETED)
        .checkThatFriendsAreEmpty();
    PeopleLogin.open(page, addressee)
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }

  @Test
  @DisplayName("После удаления получателем дружба исчезает у обоих пользователей")
  void shouldRemoveFriendAsAddressee(Page page, @Session @User(friends = 1) UserSession requester) {
    TestUser user = requester.user();
    PeopleLogin.open(page, user.friends().getFirst())
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(user.username())
        .clickRemove(user.username())
        .checkThatNotification(Notification.FRIEND_DELETED)
        .checkThatFriendsAreEmpty();
    requester.mainPage()
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }
}
