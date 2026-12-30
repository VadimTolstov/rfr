package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ScreenshotAnimations;
import com.microsoft.playwright.options.ScreenshotCaret;
import io.qameta.allure.Step;
import io.student.rangiffler.visual.BaselineStore;
import io.student.rangiffler.visual.ScreenshotAssertions;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.domain.Notification;
import io.student.rangiffler.ui.component.PhotoCard;
import io.student.rangiffler.ui.component.PhotoDialog;
import io.student.rangiffler.ui.component.Snackbar;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertAll;

/**
 * Encapsulates the travel feed, its country filters and its photo cards.
 */
public final class MyTravelsPage {
    public static final String URL = TestConfig.frontUrl() + "/my-travels";

    private static final String ONLY_MY_TRAVELS = "Only my travels";
    private static final String WITH_FRIENDS = "With friends";
    private static final String RESET_COUNTRY_FILTER = "Reset country filter";
    private static final Pattern VISITED_COUNTRIES = Pattern.compile("^[0-9]+ countr(?:y|ies) visited$");
    private static final String COUNTRY_FILTER_PREFIX = "Country filter: ";

    private final Page page;
    private final Locator feed;
    private final Locator cards;
    private final Locator skeletons;
    private final Locator onlyMyTravels;
    private final Locator withFriends;
    private final Locator visitedCountries;
    private final Locator countries;

    public MyTravelsPage(Page page) {
        this.page = page;
        feed = page.getByTestId("photo-feed");
        cards = page.getByRole(AriaRole.ARTICLE);
        skeletons = page.getByTestId("feed-skeletons");
        onlyMyTravels = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(ONLY_MY_TRAVELS).setExact(true));
        withFriends = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(WITH_FRIENDS).setExact(true));
        visitedCountries = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(VISITED_COUNTRIES));
        countries = page.getByRole(AriaRole.DIALOG,
            new Page.GetByRoleOptions().setName("Photos per country").setExact(true)
        );
    }

    @Step("Во время загрузки ленты видны заглушки вместо карточек фото")
    public MyTravelsPage checkThatFeedIsLoading() {
        assertAll("Лента в ожидании фотографий",
            () -> PlaywrightAssertions.assertThat(skeletons).isVisible(),
            () -> PlaywrightAssertions.assertThat(cards).hasCount(0)
        );
        return this;
    }

    @Step("Заглушки фотографий исчезли")
    public MyTravelsPage checkThatSkeletonsAreHidden() {
        PlaywrightAssertions.assertThat(skeletons).isHidden();
        return this;
    }

    @Step("Проверить, что отображается {count} карточек фото")
    public MyTravelsPage checkThatCardCount(int count) {
        PlaywrightAssertions.assertThat(cards).hasCount(count);
        return this;
    }

    @Step("Проверить страны, описания и изображения карточек путешествий")
    public MyTravelsPage checkThatCards(List<MockPhoto> photos) {
        assertAll("Лента путешествий не соответствует ожидаемым карточкам",
            photos.stream().<Executable>map(photo -> () -> new PhotoCard(
                page.getByRole(AriaRole.ARTICLE, new Page.GetByRoleOptions()
                    .setName(photo.country() + " " + photo.description()).setExact(true)),
                photo.description()
            ).checkThatImage(photo.image()))
        );
        return this;
    }

    @Step("Отобразить только мои путешествия")
    public MyTravelsPage clickOnlyMyTravels() {
        onlyMyTravels.click();
        return this;
    }

    @Step("Отобразить путешествия с друзьями")
    public MyTravelsPage clickWithFriends() {
        withFriends.click();
        return this;
    }

    @Step("Открыть диалог добавления фотографии")
    public PhotoDialog clickAddPhoto() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add photo").setExact(true)).click();
        return new PhotoDialog(page);
    }

    @Step("Открыть список посещённых стран")
    public MyTravelsPage clickVisitedCountries() {
        visitedCountries.click();
        return this;
    }

    @Step("Проверить ARIA-снимок счётчика «{label}» и открытого списка стран")
    public MyTravelsPage checkThatCountriesAriaSnapshot(String label) {
        assertAll("Счётчик «" + label + "» и диалог посещённых стран не соответствуют ленте",
            () -> PlaywrightAssertions.assertThat(visitedCountries).hasAttribute("aria-haspopup", "dialog"),
            () -> PlaywrightAssertions.assertThat(visitedCountries).matchesAriaSnapshot("""
                - button "%s" [expanded]:
                  - /children: deep-equal
                """.formatted(label)),
            () -> PlaywrightAssertions.assertThat(countries).matchesAriaSnapshot("""
                - dialog "Photos per country":
                  - /children: deep-equal
                  - heading "Photos per country" [level=6]
                  - list:
                    - listitem:
                      - button "United States"
                      - text: "1"
                    - listitem:
                      - button "Netherlands"
                      - text: "1"
                    - listitem:
                      - button "France"
                      - text: "1"
                    - listitem:
                      - button "Russian Federation"
                      - text: "1"
                """)
        );
        return this;
    }

    @Step("Отобразить путешествия в {country}")
    public MyTravelsPage filterByCountry(String country) {
        clickVisitedCountries();
        countries.getByText(country, new Locator.GetByTextOptions().setExact(true)).click();
        return this;
    }

    private Locator countryFilter(String country) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(COUNTRY_FILTER_PREFIX + country).setExact(true));
    }

    @Step("Выбран фильтр страны {country}")
    public MyTravelsPage checkThatCountryFilter(String country) {
        PlaywrightAssertions.assertThat(countryFilter(country)).isVisible();
        return this;
    }

    @Step("Фильтр страны {country} отключен")
    public MyTravelsPage checkThatNoCountryFilter(String country) {
        PlaywrightAssertions.assertThat(countryFilter(country)).hasCount(0);
        return this;
    }

    @Step("Отключить фильтр по стране {country}")
    public MyTravelsPage clickResetCountryFilter(String country) {
        countryFilter(country)
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(RESET_COUNTRY_FILTER).setExact(true))
                .click();
        return this;
    }

    @Step("Проверяем, что текст отображения стран соответствует {text}")
    public MyTravelsPage checkThatVisitedCountries(String text) {
        PlaywrightAssertions.assertThat(visitedCountries).hasText(text);
        return this;
    }

    @Step("Проверить, что в меню действий с фото виден пункт Delete")
    public MyTravelsPage checkThatPhotoMenuOpened() {
        PlaywrightAssertions.assertThat(deleteItem()).isVisible();
        return this;
    }

    @Step("Удалить фото из карточки «{description}»")
    public MyTravelsPage deletePhoto(String description) {
        card(description).openOwnerMenu();
        deleteItem().click();
        return this;
    }

    private Locator deleteItem() {
        return page.getByRole(AriaRole.MENU)
            .getByRole(AriaRole.MENUITEM, new Locator.GetByRoleOptions().setName("Delete").setExact(true));
    }

    @Step("Проверить уведомление об удалении фото")
    public MyTravelsPage checkThatPhotoWasDeleted() {
        new Snackbar(page).checkThatShown(Notification.POST_DELETED);
        return this;
    }

    @Step("Перезагрузить страницу путешествий")
    public MyTravelsPage reload() {
        page.reload();
        return this;
    }

    @Step("Найти карточку с описанием {description}")
    public PhotoCard card(String description) {
        Locator card = cards.filter(new Locator.FilterOptions().setHas(
                page.getByText(description, new Page.GetByTextOptions().setExact(true))
        ));
        return new PhotoCard(card, description);
    }

    @Step("Сравнить содержимое ленты без шапки и кнопки Add photo с эталоном {name}")
    public MyTravelsPage checkThatCardsScreenshot(String name) {
      PlaywrightAssertions.assertThat(feed).hasAttribute("aria-busy", "false");
      feed.getByRole(AriaRole.IMG).all().forEach(image -> PlaywrightAssertions.assertThat(image).hasJSProperty("complete", true));
      // Fixed controls outside the feed overlap cards when the feed exceeds the viewport.
      Locator.ScreenshotOptions options = new Locator.ScreenshotOptions()
          .setAnimations(ScreenshotAnimations.DISABLED)
          .setCaret(ScreenshotCaret.HIDE)
          .setStyle("header, button[aria-label='Add photo'] { visibility: hidden !important; }");
      new ScreenshotAssertions(BaselineStore.current()).assertMatches(name, feed.screenshot(options));
      return this;
    }
}
