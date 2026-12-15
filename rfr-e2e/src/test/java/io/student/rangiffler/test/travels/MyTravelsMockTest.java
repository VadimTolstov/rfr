package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.AwaitedGqlOperation;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.MyTravelsPage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Verifies the contents and controls of the mock travel feed.
 */
@UiTest
public final class MyTravelsMockTest {
    private static final List<MockPhoto> ALL = List.of(MockPhoto.values());
    private static final List<MockPhoto> OWN = Arrays.stream(MockPhoto.values()).filter(MockPhoto::own).toList();

    @Test
    @Disabled("Не реализовано в rfr-api")
    @DisplayName("После удаления Амстердама и перезагрузки в ленте остаются Париж, Петербург и Нью-Йорк")
    void deletedPhotoStaysRemovedAfterReload(@User TestUser user, Page page, GqlStubs stubs) {
        List<MockPhoto> remaining = List.of(MockPhoto.PARIS, MockPhoto.SAINT_PETERSBURG, MockPhoto.NEW_YORK);
        MyTravelsPage travels = TravelsLogin.open(page, user)
            .checkThatCardCount(OWN.size())
            .checkThatCards(OWN);
        stubs.shouldReturnBody("GetFeed", "graphql/get-feed-without-amsterdam.json");
        travels.deletePhoto(MockPhoto.AMSTERDAM.description())
            .checkThatPhotoWasDeleted()
            .checkThatCardCount(remaining.size())
            .checkThatCards(remaining);
        new AwaitedGqlOperation(page, "GetFeed", travels::reload).await();
        travels.checkThatCardCount(remaining.size())
            .checkThatCards(remaining);
    }

    @Test
    @DisplayName("Отображаются только мои путешествия на mock-ленте")
    void onlyMyTravelsShowsOwnPhotos(@User TestUser user, Page page) {
        TravelsLogin.open(page, user)
                .checkThatCardCount(4)
                .checkThatCards(OWN)
                .checkThatVisitedCountries("4 countries visited");
    }

    @Test
    @DisplayName("Отображаются путешествия с друзьями на mock-ленте")
    void withFriendsAddsFriendsPhotos(@User TestUser user, Page page) {
        TravelsLogin.open(page, user)
                .clickWithFriends()
                .checkThatCardCount(7)
                .checkThatCards(ALL)
                .checkThatVisitedCountries("7 countries visited");
    }

    @Test
    @DisplayName("Переход с путешествий с друзей на мои на mock-ленте")
    void onlyMyTravelsHidesFriendsPhotosAgain(@User TestUser user, Page page) {
        TravelsLogin.open(page, user)
                .clickWithFriends()
                .checkThatCardCount(7)
                .checkThatCards(ALL)
                .checkThatVisitedCountries("7 countries visited")
                .clickOnlyMyTravels()
                .checkThatCardCount(4)
                .checkThatCards(OWN)
                .checkThatVisitedCountries("4 countries visited");
    }

    @Test
    @DisplayName("Проверка фильтра и его сброс на mock-ленте")
    void countryFilterNarrowsFeedUntilReset(@User TestUser user, Page page) {
        TravelsLogin.open(page, user)
                .filterByCountry(MockPhoto.AMSTERDAM.country())
                .checkThatCardCount(1)
                .checkThatCards(List.of(MockPhoto.AMSTERDAM))
                .checkThatCountryFilter(MockPhoto.AMSTERDAM.country())
                .clickResetCountryFilter(MockPhoto.AMSTERDAM.country())
                .checkThatNoCountryFilter(MockPhoto.AMSTERDAM.country())
                .checkThatCardCount(4)
                .checkThatCards(OWN);
    }

    @Test
    @DisplayName("У моей карточки есть кнопка Actions, у карточки друзей нет на mock-ленте")
    void ownerMenuOnlyOnOwnPhotos(@User TestUser user, Page page) {
        MyTravelsPage myTravelsPage = TravelsLogin.open(page, user)
                .clickWithFriends()
                .checkThatCardCount(7)
                .checkThatCards(ALL);
        myTravelsPage.card(MockPhoto.AMSTERDAM.description())
                .checkThatOwnerMenuVisible();
        myTravelsPage.card(MockPhoto.THAILAND.description())
                .checkThatOwnerMenuAbsent();
    }

    @Test
    @DisplayName("Карточка отображает лайки на mock-ленте")
    void cardShowsMockLikes(@User TestUser user, Page page) {
        TravelsLogin.open(page, user)
                .checkThatCardCount(4)
                .checkThatCards(OWN)
                .card(MockPhoto.PARIS.description())
                .checkThatLikes("2 likes");
    }
}
