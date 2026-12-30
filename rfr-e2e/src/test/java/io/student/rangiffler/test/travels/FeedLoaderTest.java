package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlOperationName;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.network.HeldOperation;
import io.student.rangiffler.ui.page.MyTravelsPage;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies that the travel feed replaces loading placeholders with the user's photos. */
@UiTest
public final class FeedLoaderTest {
    @Test
    @DisplayName("При загрузке ленты заглушки сменяются карточками моих путешествий")
    void skeletonsGiveWayToPhotos(Page page, GqlStubs stubs, @User TestUser user) {
        HeldOperation request = stubs.hold(GqlOperationName.GET_FEED);
        MyTravelsPage travels = TravelsLogin.open(page, user);
        request.await(page);
        travels.checkThatFeedIsLoading();
        request.release();
        List<MockPhoto> photos = Arrays.stream(MockPhoto.values()).filter(MockPhoto::own).toList();
        travels.checkThatSkeletonsAreHidden()
            .checkThatCardCount(photos.size())
            .checkThatCards(photos);
    }
}
