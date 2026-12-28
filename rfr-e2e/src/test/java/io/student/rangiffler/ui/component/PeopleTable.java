package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.FilterOptions;
import com.microsoft.playwright.Locator.GetByRoleOptions;
import com.microsoft.playwright.Locator.GetByTextOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ScreenshotAnimations;
import com.microsoft.playwright.options.ScreenshotCaret;
import io.qameta.allure.Step;
import io.student.rangiffler.domain.FriendStatus;
import io.student.rangiffler.domain.PeopleAction;
import io.student.rangiffler.visual.BaselineStore;
import io.student.rangiffler.visual.ScreenshotAssertions;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

/**
 * Owns the active people table, its search and its rows.
 */
public final class PeopleTable {
    private static final String SEARCH_PEOPLE = "search people";
    private static final String SEARCH = "search";
    private final Page page;
    private final Locator panel;
    private final Locator loader;

    public PeopleTable(Page page) {
        this.page = page;
        panel = page.getByRole(AriaRole.TABPANEL);
        loader = panel.getByRole(AriaRole.PROGRESSBAR, new GetByRoleOptions().setName("Loading users").setExact(true));
    }

    @Step("Проверить скриншот таблицы People по эталону {name}")
    public PeopleTable checkThatScreenshot(String name) {
        checkThatLoaderIsHidden();
        GetByRoleOptions options = new GetByRoleOptions().setName("People").setExact(true);
        Locator people = panel.getByRole(AriaRole.TABLE, options).or(panel.getByRole(AriaRole.LIST, options));
        people.waitFor();
        // Decorative flags have an empty alt and no accessible image role.
        assertAll("Изображения пользователей People не загрузились для " + name,
            rows().locator("img").all().stream().map(image -> () -> assertThat(image).hasJSProperty("complete", true))
        );
        new ScreenshotAssertions(BaselineStore.current()).assertMatches(name, people.screenshot(
            new Locator.ScreenshotOptions().setAnimations(ScreenshotAnimations.DISABLED).setCaret(ScreenshotCaret.HIDE)
        ));
        return this;
    }

    @Step("Проверить пользователей в таблице: {usernames}")
    public PeopleTable checkThatPeople(List<String> usernames) {
        if (usernames.isEmpty()) {
            return checkThatEmpty();
        }
        Stream<Executable> checks = usernames.stream().flatMap(username -> Stream.<Executable>of(
            () -> assertThat(matchingRows(username)).hasCount(1),
            () -> assertThat(matchingRows(username)).isVisible()
        ));
        assertAll("Состав таблицы пользователей не соответствует списку " + usernames,
            Stream.concat(Stream.of(() -> assertThat(rows()).hasCount(usernames.size())), checks)
        );
        return this;
    }

    @Step("Проверить, что индикатор загрузки пользователей виден")
    public PeopleTable checkThatLoaderIsVisible() {
        assertThat(loader).isVisible();
        return this;
    }

    @Step("Проверить, что индикатор загрузки пользователей исчез")
    public PeopleTable checkThatLoaderIsHidden() {
        assertThat(loader).isHidden();
        return this;
    }

    @Step("Проверить количество действий Remove в таблице: {count}")
    public PeopleTable checkThatFriendsCount(int count) {
        assertThat(PeopleRow.button(rows(), PeopleAction.REMOVE)).hasCount(count);
        return this;
    }

    @Step("Проверить количество действий Accept в таблице: {count}")
    public PeopleTable checkThatIncomeInvitationsCount(int count) {
        assertThat(PeopleRow.button(rows(), PeopleAction.ACCEPT)).hasCount(count);
        return this;
    }

    @Step("Проверить единственную строку друга: {username}")
    public PeopleTable checkThatFriendIsDisplayed(String username) {
        return checkSingleRow(username, FriendStatus.FRIEND);
    }

    @Step("Проверить единственную строку входящей заявки: {username}")
    public PeopleTable checkThatIncomeInvitationIsDisplayed(String username) {
        return checkSingleRow(username, FriendStatus.INVITATION_RECEIVED);
    }

    @Step("Проверить единственную строку исходящей заявки: {username}")
    public PeopleTable checkThatOutcomeInvitationIsDisplayed(String username) {
        return checkSingleRow(username, FriendStatus.INVITATION_SENT);
    }

    @Step("Проверить статус {status} в строке пользователя: {username}")
    public PeopleTable checkThatFriendStatus(String username, FriendStatus status) {
        row(username).checkThatStatus(status);
        return this;
    }

    @Step("Проверить, что таблица пуста")
    public PeopleTable checkThatEmpty() {
        return checkThatEmpty("Активная вкладка списка пользователей");
    }

    @Step("Проверить пустую таблицу на вкладке {tab}")
    public PeopleTable checkThatEmpty(String tab) {
        assertAll("Таблица на вкладке «" + tab + "» не показывает пустое состояние",
            () -> assertThat(panel.getByText("There are no users yet", new GetByTextOptions().setExact(true))).isVisible(),
            () -> assertThat(rows()).hasCount(0)
        );
        return this;
    }

    @Step("Найти в таблице пользователя: {username}")
    public PeopleTable searchPeople(String username) {
        panel.getByRole(AriaRole.TEXTBOX, new GetByRoleOptions().setName(SEARCH_PEOPLE).setExact(true)).fill(username);
        panel.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(SEARCH).setExact(true)).click();
        return this;
    }

    @Step("Нажать Add в строке пользователя: {username}")
    public PeopleTable clickAddUser(String username) {
        row(username).click(PeopleAction.ADD);
        return this;
    }

    @Step("Принять заявку от пользователя {username}")
    public PeopleTable clickAccept(String username) {
        row(username).click(PeopleAction.ACCEPT);
        return this;
    }

    @Step("Отклонить заявку от пользователя {username}")
    public PeopleTable clickDecline(String username) {
        row(username).click(PeopleAction.DECLINE);
        return this;
    }

    @Step("Отозвать заявку пользователю {username}")
    public PeopleTable clickCancel(String username) {
        row(username).clickCancel();
        return this;
    }

    @Step("Удалить пользователя {username} из друзей")
    public PeopleTable clickRemove(String username) {
        row(username).click(PeopleAction.REMOVE);
        return this;
    }

    @Step("Проверить отправленную заявку в строке пользователя: {username}")
    public PeopleTable checkThatInvitationWasSent(String username) {
        return checkThatFriendStatus(username, FriendStatus.INVITATION_SENT);
    }

    private PeopleTable checkSingleRow(String username, FriendStatus status) {
        assertAll("Таблица не показывает единственную строку пользователя " + username + " со статусом " + status,
            () -> assertThat(rows()).hasCount(1),
            () -> row(username).checkThatStatus(status)
        );
        return this;
    }

    @Step("Найти строку пользователя {username}")
    public PeopleRow row(String username) {
        return new PeopleRow(matchingRows(username), username);
    }

    private Locator matchingRows(String username) {
        Locator name = page.getByText(username, new Page.GetByTextOptions().setExact(true));
        return rows().filter(new FilterOptions().setHas(name));
    }

    private Locator rows() {
        return panel.getByTestId("people-row");
    }
}
