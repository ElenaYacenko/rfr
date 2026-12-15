package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import java.nio.file.Path;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class ProfilePage {

  public static final String URL = TestConfig.frontUrl() + "/profile";

  private final Page page;
  private final Locator firstNameInput;
  private final Locator surnameInput;
  private final Locator usernameInput;
  private final Locator locationCombobox;
  private final Locator locationOptions;
  private final Locator avatarInput;
  private final Locator avatarImage;
  private final Locator saveButton;
  private final Locator resetButton;
  private final Locator successMessage;

  public ProfilePage(Page page) {
    this.page = page;
    this.firstNameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("First Name"));
    this.surnameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Surname"));
    this.usernameInput = page.getByLabel("Username", new Page.GetByLabelOptions().setExact(true));
    this.locationCombobox = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Location"));
    this.locationOptions = page.getByRole(AriaRole.OPTION);
    this.avatarInput = page.locator("main #image__input");
    this.avatarImage = page.locator("main .MuiAvatar-root img");
    this.saveButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"));
    this.resetButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Reset"));
    this.successMessage = page.getByText("Your profile is successfully updated");
  }

  @Step("Открыть профиль")
  public ProfilePage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Перезагрузить страницу профиля")
  public ProfilePage reload() {
    page.reload();
    return this;
  }

  @Step("Ввести имя {firstName}")
  public ProfilePage setFirstName(String firstName) {
    firstNameInput.fill(firstName);
    return this;
  }

  @Step("Ввести фамилию {surname}")
  public ProfilePage setSurname(String surname) {
    surnameInput.fill(surname);
    return this;
  }

  @Step("Выбрать страну {country}")
  public ProfilePage setLocation(String country) {
    locationCombobox.click();
    locationOptions
        .locator(String.format(":scope:has(img[alt='%s'])", country))
        .click();
    return this;
  }

  @Step("Загрузить аватар")
  public ProfilePage uploadAvatar(Path file) {
    avatarInput.setInputFiles(file);
    return this;
  }

  @Step("Заполнить профиль: {firstName} {surname}, страна {country}")
  public ProfilePage fillProfileForm(String firstName, String surname, String country) {
    return setFirstName(firstName)
        .setSurname(surname)
        .setLocation(country);
  }

  @Step("Сбросить изменения профиля")
  public ProfilePage reset() {
    resetButton.click();
    return this;
  }

  @Step("Сохранить профиль")
  public ProfilePage save() {
    saveButton.click();
    return this;
  }

  @Step("Проверить, что в профиле указано имя пользователя {username}")
  public ProfilePage checkThatUsernameIs(String username) {
    assertThat(usernameInput).hasValue(username);
    return this;
  }

  @Step("Проверить, что в профиле указано имя {firstName}")
  public ProfilePage checkThatFirstNameIs(String firstName) {
    assertThat(firstNameInput).hasValue(firstName);
    return this;
  }

  @Step("Проверить, что в профиле указана фамилия {surname}")
  public ProfilePage checkThatSurnameIs(String surname) {
    assertThat(surnameInput).hasValue(surname);
    return this;
  }

  @Step("Проверить, что в профиле выбрана страна {country}")
  public ProfilePage checkThatLocationIs(String country) {
    assertThat(locationCombobox).containsText(country);
    return this;
  }

  @Step("Проверить, что профиль успешно обновлён")
  public ProfilePage checkThatProfileUpdated() {
    assertThat(successMessage).isVisible();
    return this;
  }

  @Step("Проверить, что аватар загружен")
  public ProfilePage checkThatAvatarIsUploaded() {
    assertThat(avatarImage).isVisible();
    return this;
  }
}
