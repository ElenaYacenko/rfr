package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.config.PlaywrightConfig;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.utils.RandomDataUtils.randomPassword;
import static io.student.rangiffler.utils.RandomDataUtils.randomUsername;

@Tag("deep")
@UsePlaywright(PlaywrightConfig.class)
final class LoginNegativeTest {

  private static final String WRONG_PASSWORD = "wrong-password";
  private static final String BAD_CREDENTIALS_MESSAGE = "Bad credentials";

  @Test
  void signInWithWrongPassword(@User TestUser user, Page page) {
    new LandingPage(page)
        .open()
        .login()
        .signInExpectingError(user.username(), WRONG_PASSWORD)
        .checkThatSignInFailedWith(BAD_CREDENTIALS_MESSAGE);
  }

  @Test
  void signInWithUnknownUser(Page page) {
    new LandingPage(page)
        .open()
        .login()
        .signInExpectingError(randomUsername(), randomPassword())
        .checkThatSignInFailedWith(BAD_CREDENTIALS_MESSAGE);
  }
}
