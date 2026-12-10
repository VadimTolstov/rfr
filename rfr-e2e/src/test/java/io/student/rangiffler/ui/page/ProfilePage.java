package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Page.GetByLabelOptions;
import com.microsoft.playwright.Page.GetByRoleOptions;
import com.microsoft.playwright.Page.GetByTextOptions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.domain.Notification;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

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
    firstNameInput = page.getByLabel(Notification.FIRST_NAME.text(), new GetByLabelOptions().setExact(true));
    surnameInput = page.getByLabel(Notification.SURNAME.text(), new GetByLabelOptions().setExact(true));
    locationSelect = page.getByRole(AriaRole.COMBOBOX,
        new GetByRoleOptions().setName(Notification.LOCATION.text()).setExact(true));
    avatarInput = page.getByLabel(Notification.UPDATE_AVATAR.text(), new GetByLabelOptions().setExact(true));
    avatarImage = page.getByRole(AriaRole.MAIN).getByRole(AriaRole.IMG,
        new Locator.GetByRoleOptions().setName(AVATAR_ACCESSIBLE_NAME).setExact(true));
    saveButton = page.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(Notification.SAVE.text()).setExact(true));
    resetButton = page.getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName(Notification.RESET.text()).setExact(true));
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
    PlaywrightAssertions.assertThat(page.getByText(Notification.PROFILE_SAVED.text(),
        new GetByTextOptions().setExact(true))).isVisible();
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

  @Override
  public String toString() {
    return "ProfilePage{firstNameInput=" + firstNameInput
      + ", surnameInput=" + surnameInput
      + ", locationSelect=" + locationSelect
      + ", avatarInput=" + avatarInput
      + ", avatarImage=" + avatarImage
      + ", saveButton=" + saveButton
      + ", resetButton=" + resetButton
      + '}';
  }
}
