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

  @Test
  void savesFirstName(@User TestUser user, Page page) {
    openProfile(page, user)
        .setFirstName("Jean")
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstNameIs("Jean");
  }

  @Test
  void savesSurname(@User TestUser user, Page page) {
    openProfile(page, user)
        .setSurname("Dupont")
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatSurnameIs("Dupont");
  }

  @Test
  void changesLocation(@User TestUser user, Page page) {
    openProfile(page, user)
        .setLocation("France")
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationIs("France")
        .setLocation("Italy")
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationIs("Italy");
  }

  @Test
  void resetRestoresSavedValues(@User TestUser user, Page page) {
    openProfile(page, user)
        .fillProfileForm("Jean", "Dupont", "France")
        .save()
        .checkThatProfileUpdated()
        .setFirstName("Ivan")
        .setSurname("Petrov")
        .setLocation("Italy")
        .reset()
        .checkThatFirstNameIs("Jean")
        .checkThatSurnameIs("Dupont")
        .checkThatLocationIs("France");
  }

  @Test
  void uploadsAvatar(@User TestUser user, Page page) throws Exception {
    Path avatar = Paths.get(getClass().getResource("/images/avatar.png").toURI());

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
