package io.student.rangiffler.test.people;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.Session;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.session.GuestSession;
import io.student.rangiffler.session.UserSession;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.LoginPage;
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
    new LoginPage(page)
        .open()
        .clickLogin()
        .fillLoginForm(sender.username(), sender.password())
        .clickSignIn()
        .clickPeople()
        .clickAllPeopleTab()
        .searchPeople(recipient.user().username())
        .clickAddUser(recipient.user().username())
        .checkThatNotification(Notification.INVITATION_SENT)
        .closeWindow();
    recipient.mainPage()
        .clickPeople()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username());
  }

  @Test
  @DisplayName("После принятия входящей заявки её отправитель появляется в друзьях")
  void shouldAcceptInvitation(@Session @User(incomeInvitations = 1) UserSession recipient) {
    String sender = recipient.user().incomeInvitations().getFirst().username();
    recipient.mainPage()
        .clickPeople()
        .clickIncomeInvitationsTab()
        .clickAccept(sender)
        .checkThatNotification(Notification.INVITATION_ACCEPTED)
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(sender);
  }

  @Test
  @DisplayName("После отклонения заявка исчезает у получателя и отправителя")
  void shouldDeclineInvitation(Page page, @User TestUser recipient, @User TestUser sender, @Session GuestSession window) {
    PeoplePage inbox = new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .fillLoginForm(recipient.username(), recipient.password())
        .clickSignIn()
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
    PeoplePage outbox = window.landingPage()
        .activate()
        .clickLogin()
        .fillLoginForm(sender.username(), sender.password())
        .clickSignIn()
        .clickPeople()
        .clickAllPeopleTab()
        .searchPeople(recipient.username())
        .clickAddUser(recipient.username())
        .checkThatNotification(Notification.INVITATION_SENT)
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationIsDisplayed(recipient.username());
    inbox.activate()
        .clickIncomeInvitationsTab()
        .checkThatIncomeInvitationIsDisplayed(sender.username())
        .clickDecline(sender.username())
        .checkThatNotification(Notification.INVITATION_DECLINED)
        .checkThatIncomeInvitationsAreEmpty()
        .closeWindow();
    outbox.activate()
        .reload()
        .clickOutcomeInvitationsTab()
        .checkThatOutcomeInvitationsAreEmpty();
  }

  @Test
  @DisplayName("После отзыва заявка исчезает у отправителя и получателя")
  void shouldCancelInvitation(Page page, @User TestUser recipient, @User TestUser sender, @Session GuestSession window) {
    PeoplePage inbox = new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .fillLoginForm(recipient.username(), recipient.password())
        .clickSignIn()
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
    PeoplePage outbox = window.landingPage()
        .activate()
        .clickLogin()
        .fillLoginForm(sender.username(), sender.password())
        .clickSignIn()
        .clickPeople()
        .clickAllPeopleTab()
        .searchPeople(recipient.username())
        .clickAddUser(recipient.username())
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
  @DisplayName("После удаления дружба исчезает из списка обоих пользователей")
  void shouldRemoveFriend(Page page, @User(friends = 1) TestUser user, @Session GuestSession window) {
    TestUser friend = user.friends().getFirst();
    PeoplePage friends = new LandingPage(page)
        .open()
        .activate()
        .clickLogin()
        .fillLoginForm(friend.username(), friend.password())
        .clickSignIn()
        .clickPeople()
        .clickFriendsTab()
        .checkThatFriendIsDisplayed(user.username());
    window.landingPage()
        .activate()
        .clickLogin()
        .fillLoginForm(user.username(), user.password())
        .clickSignIn()
        .clickPeople()
        .clickFriendsTab()
        .clickRemove(friend.username())
        .checkThatNotification(Notification.FRIEND_DELETED)
        .checkThatFriendsAreEmpty()
        .closeWindow();
    friends.activate()
        .reload()
        .clickFriendsTab()
        .checkThatFriendsAreEmpty();
  }
}
