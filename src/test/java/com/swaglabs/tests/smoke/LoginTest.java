package com.swaglabs.tests.smoke;

import com.codeborne.selenide.Selenide;
import com.swaglabs.data.InvalidLoginCase;
import com.swaglabs.data.TestData;
import com.swaglabs.data.User;
import com.swaglabs.data.UserType;
import com.swaglabs.pages.InventoryPage;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.cssClass;

@Epic("Swag Labs")
@Feature("Authentication")
public class LoginTest extends BaseTest {

    @Test(groups = "smoke", description = "Standard user logs in and lands on the Products page")
    @Story("Successful login")
    @Severity(SeverityLevel.BLOCKER)
    public void standardUserCanLogIn() {
        InventoryPage inventory = loginAsStandardUser();

        inventory.productNames().shouldHave(size(6));
        inventory.header().shouldHaveCartCount(0);
    }

    @Test(groups = "smoke", description = "Locked-out user is rejected")
    @Story("Rejected login")
    @Severity(SeverityLevel.CRITICAL)
    public void lockedOutUserCannotLogIn() {
        User locked = TestData.user(UserType.LOCKED_OUT);

        new LoginPage().open()
                .attemptLogin(locked.username(), locked.password())
                .shouldShowError("Sorry, this user has been locked out.");
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return TestData.invalidLogins().stream().map(c -> new Object[]{c}).toArray(Object[][]::new);
    }

    @Test(groups = "smoke", dataProvider = "invalidLogins", description = "Invalid credentials show an error")
    @Story("Rejected login")
    @Severity(SeverityLevel.CRITICAL)
    public void invalidCredentialsShowError(InvalidLoginCase testCase) {
        LoginPage loginPage = new LoginPage().open()
                .attemptLogin(testCase.username(), testCase.password())
                .shouldShowError(testCase.expectedError());

        loginPage.usernameField().shouldHave(cssClass("input_error"));
        loginPage.passwordField().shouldHave(cssClass("input_error"));
    }

    @Test(groups = "smoke", description = "Error banner can be dismissed")
    @Story("Rejected login")
    @Severity(SeverityLevel.MINOR)
    public void errorMessageCanBeDismissed() {
        new LoginPage().open()
                .attemptLogin("", "")
                .shouldShowError("Username is required")
                .dismissError()
                .shouldBeOpened(); 
    }

    @Test(groups = "smoke", description = "Logged-in user can log out")
    @Story("Logout")
    @Severity(SeverityLevel.CRITICAL)
    public void userCanLogOut() {
        loginAsStandardUser().header().logout().shouldBeOpened();
    }

    @Test(groups = "smoke", description = "Inventory page cannot be opened without logging in")
    @Story("Access control")
    @Severity(SeverityLevel.CRITICAL)
    public void protectedPageRequiresLogin() {
        Selenide.open("/inventory.html");

        new LoginPage()
                .shouldBeOpened()
                .shouldShowError("You can only access '/inventory.html' when you are logged in");
    }

    @Test(groups = "smoke", description = "Performance-glitch user still reaches the inventory")
    @Story("Successful login")
    @Severity(SeverityLevel.NORMAL)
    public void performanceGlitchUserCanLogIn() {
        loginAs(UserType.PERFORMANCE_GLITCH).productNames().shouldHave(size(6));
    }
}