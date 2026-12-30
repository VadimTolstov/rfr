package io.student.rangiffler.test.travels;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.MockPhoto;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.network.GqlOperationName;
import io.student.rangiffler.network.GqlPath;
import io.student.rangiffler.network.GqlStubs;
import io.student.rangiffler.ui.page.MyTravelsPage;
import io.student.rangiffler.utils.RandomDataUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies that changing the Paris like count preserves the New York counter. */
@UiTest
public final class FeedLikesPatchTest {
    @Test
    @DisplayName("Подмена лайков Парижа сохраняет исходное число лайков Нью-Йорка")
    void patchedLikesStayOnTheirCard(Page page, GqlStubs stubs, @User TestUser user) {
        int likes = RandomDataUtils.randomLikeCount();
        stubs.shouldPatchBody(GqlOperationName.GET_FEED, GqlPath.likes(MockPhoto.PARIS.description()), likes);
        MyTravelsPage travels = TravelsLogin.open(page, user);
        travels.card(MockPhoto.PARIS.description()).checkThatLikes(likes);
        travels.card(MockPhoto.NEW_YORK.description()).checkThatLikes(MockPhoto.NEW_YORK.likes());
    }
}
