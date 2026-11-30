package com.swaglabs.pages;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.swaglabs.data.User;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {

    private final SelenideElement usernameInput = $("#user-name");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement loginButton = $("#login-button");
    private final SelenideElement errorMessage = $("[data-test='error']");
    private final SelenideElement errorCloseButton = $(".error-button");

    @Step("Open login page")
    public LoginPage open() {
        Selenide.open("/");                      // relative to Configuration.baseUrl
        return shouldBeOpened();
    }

    @Step("Verify login page is displayed")
    public LoginPage shouldBeOpened() {
        usernameInput.shouldBe(visible);
        loginButton.shouldBe(visible);
        return this;
    }

    @Step("Log in")
    public InventoryPage loginAs(User user) {
        submitCredentials(user.username(), user.password());
        return new InventoryPage();
    }

    @Step("Attempt login expecting failure")
    public LoginPage attemptLogin(String username, String password) {
        submitCredentials(username, password);
        return this;
    }

    @Step("Verify login error: '{expected}'")
    public LoginPage shouldShowError(String expected) {
        errorMessage.shouldBe(visible).shouldHave(text(expected));
        return this;
    }

    @Step("Dismiss error message")
    public LoginPage dismissError() {
        errorCloseButton.click();
        errorMessage.shouldNotBe(visible);
        return this;
    }

    public SelenideElement usernameField() { return usernameInput; }
    public SelenideElement passwordField() { return passwordInput; }

    @Step("Submit username '{username}'")
    private void submitCredentials(String username, String password) {
        usernameInput.setValue(username);
        passwordInput.setValue(password);
        loginButton.click();
    }
}