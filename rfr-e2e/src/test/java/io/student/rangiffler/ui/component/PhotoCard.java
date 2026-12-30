package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions.IsInViewportOptions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ScreenshotAnimations;
import com.microsoft.playwright.options.ScreenshotCaret;
import io.qameta.allure.Step;
import io.student.rangiffler.visual.BaselineStore;
import io.student.rangiffler.visual.ScreenshotAssertions;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertAll;

/**
 * Encapsulates the controls and counters of a single travel photo.
 */
public final class PhotoCard {
    private static final String PHOTO_ACTIONS = "Photo actions";
    private final Locator card;
    private final String description;

    public PhotoCard(Locator card, String description) {
        this.card = card;
        this.description = description;
    }

    @Step("Проверить отсутствие карточки «{this.description}» в ленте")
    public PhotoCard checkThatAbsent() {
        PlaywrightAssertions.assertThat(card).hasCount(0);
        return this;
    }

    @Step("Прокрутить ленту до карточки «{this.description}»")
    public PhotoCard scrollIntoView() {
        card.evaluate("element => element.scrollIntoView({block: 'center', behavior: 'instant'})");
        return this;
    }

    @Step("Проверить, что карточка «{this.description}» целиком помещается в области просмотра")
    public PhotoCard checkThatFitsViewport() {
        PlaywrightAssertions.assertThat(card).isInViewport(new IsInViewportOptions().setRatio(1));
        return this;
    }

    @Step("Открыть меню действий карточки «{this.description}»")
    public PhotoCard openOwnerMenu() {
        ownerMenu().click();
        return this;
    }

    @Step("Проверить наличие кнопки Photo actions у карточки «{this.description}»")
    public PhotoCard checkThatOwnerMenuVisible() {
        PlaywrightAssertions.assertThat(ownerMenu())
                .isVisible();
        return this;
    }

    @Step("Проверить отсутствие кнопки Photo actions у карточки «{this.description}»")
    public PhotoCard checkThatOwnerMenuAbsent() {
        assertAll("Карточка «" + description + "» не соответствует виду без действий владельца",
            () -> PlaywrightAssertions.assertThat(card).isVisible(),
            () -> PlaywrightAssertions.assertThat(ownerMenu()).hasCount(0)
        );
        return this;
    }

    @Step("Проверить счётчик лайков у карточки «{this.description}»: {likes}")
    public PhotoCard checkThatLikes(int likes) {
        Locator button = card.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("like").setExact(true));
        assertAll("Карточка «" + description + "» должна показывать кнопку лайка и счётчик " + likes,
            () -> PlaywrightAssertions.assertThat(button).isVisible(),
            () -> PlaywrightAssertions.assertThat(card.getByTestId("photo-likes")).hasText(likesText(likes))
        );
        return this;
    }

    @Step("Проверить изображение и уникальность карточки «{this.description}»")
    public PhotoCard checkThatImage(String fragment) {
        Locator image = card.getByRole(AriaRole.IMG,
                new Locator.GetByRoleOptions().setName(description).setExact(true));
        // The fixed mock images have distinct Base64 fragments, even when the caption is unchanged.
        assertAll("Карточка «" + description + "» не уникальна или показывает неверное изображение",
            () -> PlaywrightAssertions.assertThat(card).hasCount(1),
            () -> PlaywrightAssertions.assertThat(image).isVisible(),
            () -> PlaywrightAssertions.assertThat(image).hasAttribute("src", Pattern.compile(fragment.replace("+", "[+]")))
        );
        return this;
    }

    private Locator ownerMenu() {
        return card.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(PHOTO_ACTIONS).setExact(true));
    }

    @Step("Проверить ARIA-снимок фото {this.description}: страна {country}, меню владельца {own}, лайк нажат {liked}, лайков {likes}")
    public PhotoCard checkThatAriaSnapshot(String country, boolean own, boolean liked, int likes) {
      PlaywrightAssertions.assertThat(card).matchesAriaSnapshot("""
          - article "%1$s %2$s":
            - /children: deep-equal
            - img "%2$s"
            - text: %1$s
          %3$s  - paragraph: %2$s
            - button "like" [pressed=%4$b]
            - paragraph: %5$s
          """.formatted(country, description, own ? "  - button \"Photo actions\"\n" : "", liked, likesText(likes)));
      return this;
    }

    @Step("Проверить скриншот фото {this.description} по эталону {name}")
    public PhotoCard checkThatScreenshot(String name) {
      PlaywrightAssertions.assertThat(card.getByRole(AriaRole.IMG, new Locator.GetByRoleOptions().setName(description).setExact(true)))
          .hasJSProperty("complete", true);
      new ScreenshotAssertions(BaselineStore.current()).assertMatches(name, card.screenshot(
          new Locator.ScreenshotOptions().setAnimations(ScreenshotAnimations.DISABLED).setCaret(ScreenshotCaret.HIDE)));
      return this;
    }

    private String likesText(int likes) {
      return likes + (likes == 1 ? " like" : " likes");
    }
}
