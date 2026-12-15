package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.ProfilePage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;

@Tag("deep")
@UsePlaywright
final class ProfileTest {

  private static final String FIRST_NAME = "Jean";
  private static final String SURNAME = "Dupont";
  private static final String COUNTRY = "France";
  private static final String OTHER_FIRST_NAME = "Ivan";
  private static final String OTHER_SURNAME = "Petrov";
  private static final String OTHER_COUNTRY = "Italy";
  private static final String AVATAR_RESOURCE = "/images/avatar.png";

  @Test
  void savesFirstName(@User TestUser user, Page page) {
    openProfile(page, user)
        .setFirstName(FIRST_NAME)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameIs(FIRST_NAME);
  }

  @Test
  void savesSurname(@User TestUser user, Page page) {
    openProfile(page, user)
        .setSurname(SURNAME)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatSurnameIs(SURNAME);
  }

  @Test
  void changesLocation(@User TestUser user, Page page) {
    openProfile(page, user)
        .setLocation(COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationIs(COUNTRY)
        .setLocation(OTHER_COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationIs(OTHER_COUNTRY);
  }

  @Test
  void resetRestoresSavedValues(@User TestUser user, Page page) {
    openProfile(page, user)
        .fillProfileForm(FIRST_NAME, SURNAME, COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .setFirstName(OTHER_FIRST_NAME)
        .setSurname(OTHER_SURNAME)
        .setLocation(OTHER_COUNTRY)
        .reset()
        .checkThatFirstNameIs(FIRST_NAME)
        .checkThatSurnameIs(SURNAME)
        .checkThatLocationIs(COUNTRY);
  }

  @Test
  void uploadsAvatar(@User TestUser user, Page page) throws Exception {
    Path avatar = Paths.get(getClass().getResource(AVATAR_RESOURCE).toURI());

    openProfile(page, user)
        .uploadAvatar(avatar)
        .save()
        .checkThatProfileUpdated()
        .checkThatAvatarIsUploaded();
  }

  private ProfilePage openProfile(Page page, TestUser user) {
    return new LandingPage(page)
        .open()
        .login()
        .signIn(user.username(), user.password())
        .header()
        .goToProfile();
  }
}
