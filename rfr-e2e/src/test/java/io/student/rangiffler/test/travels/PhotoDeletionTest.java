package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.AwaitedGqlOperation;
import io.student.rangiffler.network.GqlFixture;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.MyTravelsPage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

/** Verifies the travel feed after a photo is deleted. */
@UiTest
public final class PhotoDeletionTest {
    @Test
    @Disabled("Не реализовано в rfr-api")
    @DisplayName("После удаления Амстердама и перезагрузки в ленте остаются Париж, Петербург и Нью-Йорк")
    void deletedPhotoStaysRemovedAfterReload(@User TestUser user, Page page, GqlStubs stubs) {
        List<MockPhoto> original = List.of(
            MockPhoto.AMSTERDAM, MockPhoto.PARIS, MockPhoto.SAINT_PETERSBURG, MockPhoto.NEW_YORK
        );
        List<MockPhoto> remaining = List.of(MockPhoto.PARIS, MockPhoto.SAINT_PETERSBURG, MockPhoto.NEW_YORK);
        MyTravelsPage travels = TravelsLogin.open(page, user)
            .checkThatCardCount(original.size())
            .checkThatCards(original);
        stubs.shouldReturnBody(GqlFixture.FEED_WITHOUT_AMSTERDAM);
        travels.deletePhoto(MockPhoto.AMSTERDAM.description())
            .checkThatPhotoWasDeleted()
            .checkThatCardCount(remaining.size())
            .checkThatCards(remaining);
        new AwaitedGqlOperation(page, GqlFixture.FEED_WITHOUT_AMSTERDAM.operation(), travels::reload).await();
        travels.checkThatCardCount(remaining.size())
            .checkThatCards(remaining);
    }
}
