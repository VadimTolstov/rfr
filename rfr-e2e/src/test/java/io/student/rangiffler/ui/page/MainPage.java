package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.GetByRoleOptions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.HeaderComponent;

import static org.junit.jupiter.api.Assertions.assertAll;

public final class MainPage {
  public static final String URL = TestConfig.frontUrl() + "/";

  private static final String TRAVELS_MAP = "Travels map";
  private static final String PROFILE = "Profile";
  private static final String PEOPLE = "People";
  private static final String MY_MAP = "My map";

  private final Page page;
  private final Locator travelsMap;
  private final Locator profileLink;
  private final Locator peopleLink;
  private final Locator mapLink;

  public MainPage(Page page) {
    this.page = page;
    travelsMap = page.getByRole(AriaRole.HEADING, new GetByRoleOptions().setName(TRAVELS_MAP));
    profileLink = page.getByRole(AriaRole.BANNER)
        .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(PROFILE).setExact(true));
    peopleLink = page.getByRole(AriaRole.LINK, new GetByRoleOptions().setName(PEOPLE).setExact(true));
    mapLink = page.getByRole(AriaRole.LINK, new GetByRoleOptions().setName(MY_MAP).setExact(true));
  }

  @Step("Проверить, что карта путешествий отображается")
  public MainPage checkThatTravelsMapVisible() {
    PlaywrightAssertions.assertThat(travelsMap).isVisible();
    return this;
  }

  @Step("Проверить, что авторизованному пользователю доступны карта и профиль")
  public MainPage checkThatMainElementsVisible() {
    assertAll("На главной странице Rangiffler недоступна карта путешествий или профиль",
      () -> PlaywrightAssertions.assertThat(travelsMap).isVisible(),
      () -> PlaywrightAssertions.assertThat(profileLink).isVisible()
    );
    return this;
  }

  @Step("Выйти из аккаунта")
  public LandingPage clickLogout() {
    return new HeaderComponent(page).clickLogout();
  }

  @Step("Открыть профиль пользователя")
  public ProfilePage clickProfile() {
    profileLink.click();
    return new ProfilePage(page);
  }

  @Step("Открыть список пользователей")
  public PeoplePage clickPeople() {
    peopleLink.click();
    return new PeoplePage(page);
  }

    @Step("Открыть список карт")
    public  MyTravelsPage clickMyMap() {
        mapLink.click();
        return new MyTravelsPage(page);
    }

  @Override
  public String toString() {
    return "MainPage{travelsMap=" + travelsMap
      + ", profileLink=" + profileLink
      + ", peopleLink=" + peopleLink
      + ", mapLink=" + mapLink
      + '}';
  }
}
