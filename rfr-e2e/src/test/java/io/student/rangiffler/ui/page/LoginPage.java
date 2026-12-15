package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LoginPage {

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator signInButton;
  private final Locator errorMessage;

  public LoginPage(Page page) {
    this.page = page;
    this.usernameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username"));
    this.passwordInput = page.getByPlaceholder("Type your password");
    this.signInButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in"));
    this.errorMessage = page.locator(".form__error");
  }

  @Step("Ввести имя пользователя {username}")
  public LoginPage setUsername(String username) {
    usernameInput.fill(username);
    return this;
  }

  @Step("Ввести пароль")
  public LoginPage setPassword(String password) {
    passwordInput.fill(password);
    return this;
  }

  @Step("Нажать «Sign in»")
  public MainPage submit() {
    signInButton.click();
    return new MainPage(page);
  }

  @Step("Войти как пользователь {username}")
  public MainPage signIn(String username, String password) {
    return setUsername(username)
        .setPassword(password)
        .submit();
  }

  @Step("Нажать «Sign in» в ожидании ошибки")
  public LoginPage submitExpectingError() {
    signInButton.click();
    return this;
  }

  @Step("Попытаться войти как пользователь {username}")
  public LoginPage signInExpectingError(String username, String password) {
    return setUsername(username)
        .setPassword(password)
        .submitExpectingError();
  }

  @Step("Проверить, что вход не удался с сообщением {message}")
  public LoginPage checkThatSignInFailedWith(String message) {
    assertThat(errorMessage).hasText(message);
    return this;
  }
}
