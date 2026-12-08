package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.PeoplePage;
import io.student.rangiffler.ui.page.PeoplePage.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the independently prepared friendship actions through the UI. */
@UiTest
public final class FriendshipActionsTest {
  @Test
  @DisplayName("Получатель видит входящую заявку, отправленную из другой сессии")
  void recipientSeesInvitation(Page page, @User TestUser sender, @Session @User UserSession recipient) {
    PeoplePage inbox = recipient.mainPage()
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationsAreEmpty();
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(sender.username(), sender.password())
        .clickPeople()
        .sendInvitationTo(recipient.user().username())
        .checkThatNotification(Notification.INVITATION_SENT)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(recipient.user().username())
        .closeWindow();
    inbox.activate()
        .reload()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username());
  }

  @Test
  @DisplayName("После принятия заявки оба пользователя видят друг друга в друзьях")
  void shouldAcceptInvitation(Page page, @User(incomeInvitations = 1) TestUser recipient, @Session GuestSession window) {
    TestUser sender = recipient.incomeInvitations().getFirst();
    PeoplePage outbox = window.landingPage()
        .activate()
        .clickLogin()
        .loginAs(sender.username(), sender.password())
        .clickPeople()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(recipient.username());
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(recipient.username(), recipient.password())
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username())
        .clickAccept(sender.username())
        .checkThatNotification(Notification.INVITATION_ACCEPTED)
        .checkThatIncomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(sender.username())
        .closeWindow();
    outbox.activate()
        .reload()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(recipient.username());
  }

  @Test
  @DisplayName("После отклонения заявка исчезает у получателя и отправителя")
  void shouldDeclineInvitation(Page page, @User(incomeInvitations = 1) TestUser recipient, @Session GuestSession window) {
    TestUser sender = recipient.incomeInvitations().getFirst();
    PeoplePage outbox = window.landingPage()
        .activate()
        .clickLogin()
        .loginAs(sender.username(), sender.password())
        .clickPeople()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(recipient.username());
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(recipient.username(), recipient.password())
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username())
        .clickDecline(sender.username())
        .checkThatNotification(Notification.INVITATION_DECLINED)
        .checkThatIncomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty()
        .closeWindow();
    outbox.activate()
        .reload()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }

  @Test
  @DisplayName("После отзыва заявка исчезает у отправителя и получателя")
  void shouldCancelInvitation(Page page, @User TestUser recipient, @User TestUser sender, @Session GuestSession window) {
    PeoplePage inbox = new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(recipient.username(), recipient.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
    PeoplePage outbox = window.landingPage()
        .activate()
        .clickLogin()
        .loginAs(sender.username(), sender.password())
        .clickPeople()
        .sendInvitationTo(recipient.username())
        .checkThatNotification(Notification.INVITATION_SENT)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(recipient.username());
    inbox.activate()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username());
    outbox.activate()
        .clickCancel(recipient.username())
        .checkThatNotification(Notification.INVITATION_CANCELLED)
        .checkThatOutcomeInvitationsAreEmpty()
        .closeWindow();
    inbox.activate()
        .reload()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationsAreEmpty();
  }

  @Test
  @DisplayName("После удаления отправителем дружба исчезает у обоих пользователей")
  void shouldRemoveFriendAsRequester(Page page, @User(friends = 1) TestUser requester, @Session GuestSession window) {
    TestUser addressee = requester.friends().getFirst();
    PeoplePage friends = window.landingPage()
        .activate()
        .clickLogin()
        .loginAs(addressee.username(), addressee.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(requester.username());
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(requester.username(), requester.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(addressee.username())
        .clickRemove(addressee.username())
        .checkThatNotification(Notification.FRIEND_DELETED)
        .checkThatFriendsAreEmpty()
        .closeWindow();
    friends.activate()
        .reload()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }

  @Test
  @DisplayName("После удаления получателем дружба исчезает у обоих пользователей")
  void shouldRemoveFriendAsAddressee(Page page, @User(friends = 1) TestUser requester, @Session GuestSession window) {
    TestUser addressee = requester.friends().getFirst();
    PeoplePage friends = window.landingPage()
        .activate()
        .clickLogin()
        .loginAs(requester.username(), requester.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(addressee.username());
    new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .loginAs(addressee.username(), addressee.password())
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(requester.username())
        .clickRemove(requester.username())
        .checkThatNotification(Notification.FRIEND_DELETED)
        .checkThatFriendsAreEmpty()
        .closeWindow();
    friends.activate()
        .reload()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }
}
