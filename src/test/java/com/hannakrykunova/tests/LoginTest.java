package com.hannakrykunova.tests;

import com.hannakrykunova.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.hannakrykunova.utils.TestData.DEMO_PASSWORD;
import static com.hannakrykunova.utils.TestData.LOCKED_USER;
import static com.hannakrykunova.utils.TestData.STANDARD_USER;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Authentication")
@Tag("regression")
class LoginTest extends BaseTest {
    private static final String INVALID_CREDENTIALS =
            "Epic sadface: Username and password do not match any user in this service";
    private static final String USERNAME_REQUIRED = "Epic sadface: Username is required";
    private static final String INVENTORY_ACCESS_REQUIRED =
            "Epic sadface: You can only access '/inventory.html' when you are logged in.";

    @Test
    @Tag("smoke")
    @DisplayName("AUTH-001 Standard user signs in")
    @Story("Sign in")
    @Severity(SeverityLevel.BLOCKER)
    @Description("A valid public demo account reaches the products page.")
    void standardUserReachesInventory() {
        var inventory = loginAsStandardUser();

        assertAll(
                () -> assertEquals(config.baseUrl().resolve("inventory.html").getPath(), inventory.currentPath(),
                        "Valid credentials should navigate to inventory"),
                () -> assertEquals("Products", inventory.title(), "The products page title should be visible"));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(RejectedLogin.class)
    @Tag("negative")
    @DisplayName("AUTH-002 through AUTH-007 Rejected sign-in attempts")
    @Story("Reject invalid sign-ins")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Each invalid credential partition stays on the login page with its specific error.")
    void rejectedCredentialsShowExpectedError(RejectedLogin attempt) {
        var login = loginPage().open();
        login.submit(attempt.username, attempt.password);

        assertAll(
                () -> assertEquals(attempt.error, login.errorMessage(), "The login error should match the input case"),
                () -> assertEquals(config.baseUrl().getPath(), login.currentPath(), "Rejected login should stay on login"),
                () -> assertTrue(login.isLoginFormVisible(), "The login form should remain visible"));
    }

    @Test
    @DisplayName("AUTH-008 Signed-in user logs out")
    @Story("End a session")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Logout restores the login form and blocks inventory access in the same browser session.")
    void logoutEndsInventoryAccessInTheSameSession() {
        var login = loginAsStandardUser().logout();

        assertAll(
                () -> assertEquals(config.baseUrl().getPath(), login.currentPath(), "Logout should return to the login URL"),
                () -> assertTrue(login.isLoginFormVisible(), "Logout should reveal the login form"));

        var denied = login.requestProtectedInventory();
        assertEquals(INVENTORY_ACCESS_REQUIRED, denied.errorMessage(),
                "The previously authenticated browser should be denied access after logout");
    }

    @Test
    @Tag("negative")
    @DisplayName("AUTH-009 Signed-out user cannot open inventory directly")
    @Story("Protect inventory")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A fresh browser requesting the inventory URL is redirected to login and shown an access error.")
    void unauthenticatedInventoryRequestRedirectsToLogin() {
        var login = loginPage().requestProtectedInventory();

        assertAll(
                () -> assertEquals(config.baseUrl().getPath(), login.currentPath(), "Protected inventory should redirect to login"),
                () -> assertTrue(login.isLoginFormVisible(), "Redirect should reveal the login form"),
                () -> assertEquals(INVENTORY_ACCESS_REQUIRED,
                        login.errorMessage(), "The access error should identify the protected route"));
    }

    private enum RejectedLogin {
        WRONG_PASSWORD("AUTH-002 Wrong password", STANDARD_USER, "invalid-password", INVALID_CREDENTIALS),
        WRONG_USERNAME("AUTH-003 Wrong username", "unknown_user", DEMO_PASSWORD, INVALID_CREDENTIALS),
        EMPTY_USERNAME("AUTH-004 Empty username", "", DEMO_PASSWORD, USERNAME_REQUIRED),
        EMPTY_PASSWORD("AUTH-005 Empty password", STANDARD_USER, "", "Epic sadface: Password is required"),
        EMPTY_BOTH("AUTH-006 Both fields empty", "", "", USERNAME_REQUIRED),
        LOCKED_ACCOUNT("AUTH-007 Locked account", LOCKED_USER, DEMO_PASSWORD,
                "Epic sadface: Sorry, this user has been locked out.");

        private final String label;
        private final String username;
        private final String password;
        private final String error;

        RejectedLogin(String label, String username, String password, String error) {
            this.label = label;
            this.username = username;
            this.password = password;
            this.error = error;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
