package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.GetByRoleOptions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.Notification;
import io.student.rangiffler.domain.PeopleTab;
import io.student.rangiffler.ui.component.PeopleTable;
import io.student.rangiffler.ui.component.Snackbar;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static io.student.rangiffler.domain.PeopleTab.ALL_PEOPLE;
import static io.student.rangiffler.domain.PeopleTab.FRIENDS;
import static io.student.rangiffler.domain.PeopleTab.INCOME_INVITATIONS;
import static io.student.rangiffler.domain.PeopleTab.OUTCOME_INVITATIONS;
import static org.junit.jupiter.api.Assertions.assertAll;

public final class PeoplePage {
  public static final String URL = TestConfig.frontUrl() + "/people";

  private final Page page;
  private final Locator friendsTab;
  private final Locator allPeopleTab;
  private final Locator incomeInvitationsTab;
  private final Locator outcomeInvitationsTab;
  private final PeopleTable table;
  private final Snackbar notification;

  public PeoplePage(Page page) {
    this.page = page;
    friendsTab = tab(FRIENDS);
    allPeopleTab = tab(ALL_PEOPLE);
    incomeInvitationsTab = tab(INCOME_INVITATIONS);
    outcomeInvitationsTab = tab(OUTCOME_INVITATIONS);
    table = new PeopleTable(page);
    notification = new Snackbar(page);
  }

  private Locator tab(PeopleTab tab) {
    return page.getByRole(AriaRole.TAB, new GetByRoleOptions().setName(tab.toString()).setExact(true));
  }

  @Step("Проверить ARIA-снимок вкладок People и имя панели «{selected}»")
  public PeoplePage checkThatTabsAriaSnapshot(PeopleTab selected) {
    assertAll("Вкладки People и открытая панель не соответствуют выбору «" + selected + "»",
      () -> assertThat(page.getByRole(AriaRole.TABLIST)).matchesAriaSnapshot("""
        - tablist "People tabs":
          - /children: deep-equal
          - tab "%s" [selected=%b]
          - tab "%s" [selected=%b]
          - tab "%s" [selected=%b]
          - tab "%s" [selected=%b]
        """.formatted(
          FRIENDS, selected == FRIENDS, ALL_PEOPLE, selected == ALL_PEOPLE,
          OUTCOME_INVITATIONS, selected == OUTCOME_INVITATIONS, INCOME_INVITATIONS, selected == INCOME_INVITATIONS
        )),
      () -> assertThat(page.getByRole(AriaRole.TABPANEL)).hasAccessibleName(selected.toString())
    );
    return this;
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

  @Step("Обратиться к таблице активной вкладки")
  public PeopleTable table() {
    return table;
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
    table.checkThatEmpty(FRIENDS.toString());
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
    table.checkThatEmpty(INCOME_INVITATIONS.toString());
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
    table.checkThatEmpty(OUTCOME_INVITATIONS.toString());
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
    notification.checkThatShown(message);
    return this;
  }

  @Step("Проверить уведомление об ошибке отправки заявки с текстом сервера")
  public PeoplePage checkThatNotification(String text) {
    notification.checkThatShown(text);
    return this;
  }
}
