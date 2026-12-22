package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.GetByRoleOptions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.ui.component.PeopleTable;
import io.student.rangiffler.ui.component.Snackbar;
import java.util.List;

public final class PeoplePage {
  public static final String URL = TestConfig.frontUrl() + "/people";

  private static final String FRIENDS = "Friends";
  private static final String ALL_PEOPLE = "All People";
  private static final String INCOME_INVITATIONS = "Income invitations";
  private static final String OUTCOME_INVITATIONS = "Outcome invitations";

  private final Page page;
  private final Locator friendsTab;
  private final Locator allPeopleTab;
  private final Locator incomeInvitationsTab;
  private final Locator outcomeInvitationsTab;
  private final PeopleTable table;
  private final Snackbar notification;

  public PeoplePage(Page page) {
    this.page = page;
    friendsTab = page.getByRole(AriaRole.TAB, new GetByRoleOptions().setName(FRIENDS).setExact(true));
    allPeopleTab = page.getByRole(AriaRole.TAB, new GetByRoleOptions().setName(ALL_PEOPLE).setExact(true));
    incomeInvitationsTab = page.getByRole(AriaRole.TAB, new GetByRoleOptions().setName(INCOME_INVITATIONS).setExact(true));
    outcomeInvitationsTab = page.getByRole(AriaRole.TAB, new GetByRoleOptions().setName(OUTCOME_INVITATIONS).setExact(true));
    table = new PeopleTable(page);
    notification = new Snackbar(page);
  }

  @Step("Переключиться на окно со списком пользователей")
  public PeoplePage activate() {
    page.bringToFront();
    return this;
  }

  @Step("Перезагрузить страницу пользователей")
  public PeoplePage reload() {
    page.reload();
    return this;
  }

  @Step("Закрыть окно со списком пользователей")
  public void closeWindow() {
    page.close();
  }

  @Step("Открыть вкладку друзей")
  public PeoplePage clickFriendsTab() {
    friendsTab.click();
    return this;
  }

  @Step("Проверить количество друзей: {count}")
  public PeoplePage checkThatFriendsCount(int count) {
    table.checkThatFriendsCount(count);
    return this;
  }

  @Step("Проверить пользователей на текущей вкладке: {usernames}")
  public PeoplePage checkThatPeople(List<String> usernames) {
    table.checkThatPeople(usernames);
    return this;
  }

  @Step("Проверить друга: {username}")
  public PeoplePage checkThatFriendIsDisplayed(String username) {
    table.checkThatFriendIsDisplayed(username);
    return this;
  }

  @Step("Проверить пустое состояние вкладки друзей")
  public PeoplePage checkThatFriendsAreEmpty() {
    table.checkThatEmpty(FRIENDS);
    return this;
  }

  @Step("Открыть вкладку входящих заявок")
  public PeoplePage clickIncomeInvitationsTab() {
    incomeInvitationsTab.click();
    return this;
  }

  @Step("Проверить количество входящих заявок: {count}")
  public PeoplePage checkThatIncomeInvitationsCount(int count) {
    table.checkThatIncomeInvitationsCount(count);
    return this;
  }

  @Step("Проверить входящую заявку от пользователя: {username}")
  public PeoplePage checkThatIncomeInvitationIsDisplayed(String username) {
    table.checkThatIncomeInvitationIsDisplayed(username);
    return this;
  }

  @Step("Проверить пустое состояние вкладки входящих заявок")
  public PeoplePage checkThatIncomeInvitationsAreEmpty() {
    table.checkThatEmpty(INCOME_INVITATIONS);
    return this;
  }

  @Step("Открыть вкладку исходящих заявок")
  public PeoplePage clickOutcomeInvitationsTab() {
    outcomeInvitationsTab.click();
    return this;
  }

  @Step("Проверить исходящую заявку пользователю: {username}")
  public PeoplePage checkThatOutcomeInvitationIsDisplayed(String username) {
    table.checkThatOutcomeInvitationIsDisplayed(username);
    return this;
  }

  @Step("Проверить пустое состояние вкладки исходящих заявок")
  public PeoplePage checkThatOutcomeInvitationsAreEmpty() {
    table.checkThatEmpty(OUTCOME_INVITATIONS);
    return this;
  }

  @Step("Открыть вкладку всех пользователей")
  public PeoplePage clickAllPeopleTab() {
    allPeopleTab.click();
    return this;
  }

  public PeoplePage checkThatLoaderIsVisible() {
    table.checkThatLoaderIsVisible();
    return this;
  }

  public PeoplePage checkThatLoaderIsHidden() {
    table.checkThatLoaderIsHidden();
    return this;
  }

  @Step("Найти пользователя: {username}")
  public PeoplePage searchPeople(String username) {
    table.searchPeople(username);
    return this;
  }

  @Step("Отправить заявку пользователю: {username}")
  public PeoplePage clickAddUser(String username) {
    table.clickAddUser(username);
    return this;
  }

  @Step("Отправить заявку в друзья пользователю {username}")
  public PeoplePage sendInvitationTo(String username) {
    return clickAllPeopleTab()
        .searchPeople(username)
        .clickAddUser(username);
  }

  @Step("Проверить статус {status} в строке пользователя: {username}")
  public PeoplePage checkStatus(String username, FriendStatus status) {
    table.checkThatFriendStatus(username, status);
    return this;
  }

  @Step("Проверить, что заявка отправлена пользователю: {username}")
  public PeoplePage checkThatInvitationWasSent(String username) {
    table.checkThatInvitationWasSent(username);
    return this;
  }

  @Step("Принять заявку от пользователя {username}")
  public PeoplePage clickAccept(String username) {
    table.clickAccept(username);
    return this;
  }

  @Step("Отклонить заявку от пользователя {username}")
  public PeoplePage clickDecline(String username) {
    table.clickDecline(username);
    return this;
  }

  @Step("Отозвать заявку пользователю {username}")
  public PeoplePage clickCancel(String username) {
    table.clickCancel(username);
    return this;
  }

  @Step("Удалить пользователя {username} из друзей")
  public PeoplePage clickRemove(String username) {
    table.clickRemove(username);
    return this;
  }

  @Step("Проверить уведомление о результате действия")
  public PeoplePage checkThatNotification(Notification message) {
    notification.checkThatMessageIsVisible(message.text);
    return this;
  }

  @Override
  public String toString() {
    return "PeoplePage{friendsTab=" + friendsTab
      + ", allPeopleTab=" + allPeopleTab
      + ", incomeInvitationsTab=" + incomeInvitationsTab
      + ", outcomeInvitationsTab=" + outcomeInvitationsTab
      + ", table=" + table
      + ", notification=" + notification
      + '}';
  }

  /** Represents the app's success messages for friendship actions. */
  public enum Notification {
    INVITATION_SENT("Invitation sent"),
    INVITATION_ACCEPTED("Invitation accepted"),
    INVITATION_DECLINED("Invitation declined"),
    INVITATION_CANCELLED("Invitation cancelled"),
    FRIEND_DELETED("Friend deleted");

    private final String text;

    Notification(String text) {
      this.text = text;
    }
  }
}
