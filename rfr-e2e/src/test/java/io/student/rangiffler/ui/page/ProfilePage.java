package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.GetByLabelOptions;
import com.microsoft.playwright.Page.GetByRoleOptions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ScreenshotAnimations;
import com.microsoft.playwright.options.ScreenshotCaret;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.domain.Notification;
import io.student.rangiffler.domain.ProfileLabel;
import io.student.rangiffler.ui.component.Snackbar;
import io.student.rangiffler.visual.BaselineStore;
import io.student.rangiffler.visual.ScreenshotAssertions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/** Represents the current user's profile and its editable fields. */
public final class ProfilePage {
  public static final String URL = TestConfig.frontUrl() + "/profile";

  private static final String AVATAR_ACCESSIBLE_NAME = "";

  private final Page page;
  private final Locator firstNameInput;
  private final Locator surnameInput;
  private final Locator locationSelect;
  private final Locator avatarInput;
  private final Locator avatarImage;
  private final Locator saveButton;
  private final Locator resetButton;

  public ProfilePage(Page page) {
    this.page = page;
    firstNameInput = page.getByLabel(ProfileLabel.FIRST_NAME.toString(), new GetByLabelOptions().setExact(true));
    surnameInput = page.getByLabel(ProfileLabel.SURNAME.toString(), new GetByLabelOptions().setExact(true));
    locationSelect = page.getByRole(AriaRole.COMBOBOX,
        new GetByRoleOptions().setName(ProfileLabel.LOCATION.toString()).setExact(true));
    avatarInput = page.getByLabel(ProfileLabel.UPDATE_AVATAR.toString(), new GetByLabelOptions().setExact(true));
    avatarImage = page.getByRole(AriaRole.MAIN).getByRole(AriaRole.IMG,
        new Locator.GetByRoleOptions().setName(AVATAR_ACCESSIBLE_NAME).setExact(true));
    saveButton = page.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(ProfileLabel.SAVE.toString()).setExact(true));
    resetButton = page.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(ProfileLabel.RESET.toString()).setExact(true));
  }

  @Step("Открыть профиль пользователя")
  public ProfilePage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Заполнить профиль: {firstName} / {surname}")
  public ProfilePage fillProfileForm(String firstName, String surname) {
    firstNameInput.fill(firstName);
    surnameInput.fill(surname);
    return this;
  }

  @Step("Выбрать страну профиля: {countryName}")
  public ProfilePage selectLocation(String countryName) {
    locationSelect.click();
    Locator options = page.getByRole(AriaRole.OPTION);
    Locator countryImage = page.getByRole(AriaRole.IMG,
        new GetByRoleOptions().setName(countryName).setExact(true));
    options.filter(new Locator.FilterOptions().setHas(countryImage)).click();
    return this;
  }

  @Step("Загрузить аватар из файла: {avatarPath}")
  public ProfilePage uploadAvatar(Path avatarPath) {
    avatarInput.setInputFiles(avatarPath);
    return this;
  }

  @Step("Сохранить профиль")
  public ProfilePage clickSave() {
    saveButton.click();
    return this;
  }

  @Step("Проверить уведомление об успешном сохранении профиля")
  public ProfilePage checkThatProfileWasSaved() {
    new Snackbar(page).checkThatShown(Notification.PROFILE_SAVED);
    return this;
  }

  @Step("Сбросить изменения профиля")
  public ProfilePage clickReset() {
    resetButton.click();
    return this;
  }

  @Step("Перезагрузить страницу профиля")
  public ProfilePage reload() {
    page.reload();
    return this;
  }

  @Step("Проверить логин профиля {username}")
  public ProfilePage checkThatUsername(String username) {
    PlaywrightAssertions.assertThat(page.getByRole(AriaRole.TEXTBOX,
      new GetByRoleOptions().setName("Username").setExact(true)
    )).hasValue(username);
    return this;
  }

  @Step("Проверить скриншот профиля по эталону {name}")
  public ProfilePage checkThatScreenshot(String name) {
    // The main landmark is only 100px high and the form extends beyond its bounds.
    Locator form = page.getByRole(AriaRole.MAIN).locator("form");
    PlaywrightAssertions.assertThat(locationSelect.getByRole(AriaRole.IMG)).hasJSProperty("complete", true);
    Locator.ScreenshotOptions options = new Locator.ScreenshotOptions()
      .setAnimations(ScreenshotAnimations.DISABLED)
      .setCaret(ScreenshotCaret.HIDE)
      .setStyle("header { visibility: hidden !important; }");
    new ScreenshotAssertions(BaselineStore.current()).assertMatches(name, form.screenshot(options));
    return this;
  }

  @Step("Проверить имя: {firstName}")
  public ProfilePage checkThatFirstName(String firstName) {
    PlaywrightAssertions.assertThat(firstNameInput).hasValue(firstName);
    return this;
  }

  @Step("Проверить фамилию: {surname}")
  public ProfilePage checkThatSurname(String surname) {
    PlaywrightAssertions.assertThat(surnameInput).hasValue(surname);
    return this;
  }

  @Step("Проверить страну профиля: {countryName}")
  public ProfilePage checkThatLocation(String countryName) {
    PlaywrightAssertions.assertThat(locationSelect).hasText(countryName);
    return this;
  }

  @Step("Проверить, что аватар отображается")
  public ProfilePage checkThatAvatarIsDisplayed() {
    PlaywrightAssertions.assertThat(avatarImage).isVisible();
    return this;
  }

  @Step("Проверить аватар после загрузки из файла: {avatarPath}")
  public ProfilePage checkThatAvatarMatches(Path avatarPath) throws IOException {
    String mimeType = avatarPath.toString().endsWith(".png") ? "image/png" : "image/jpeg";
    String expectedSrc = "data:" + mimeType + ";base64,"
        + Base64.getEncoder().encodeToString(Files.readAllBytes(avatarPath));
    PlaywrightAssertions.assertThat(avatarImage)
        .hasAttribute("src", expectedSrc);
    return this;
  }
}
