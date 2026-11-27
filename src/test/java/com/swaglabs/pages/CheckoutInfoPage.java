package com.swaglabs.pages;

import com.codeborne.selenide.SelenideElement;
import com.swaglabs.data.CheckoutInfo;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class CheckoutInfoPage extends BasePage<CheckoutInfoPage> {

    private final SelenideElement firstNameInput = $("#first-name");
    private final SelenideElement lastNameInput = $("#last-name");
    private final SelenideElement postalCodeInput = $("#postal-code");
    private final SelenideElement continueButton = $("#continue");
    private final SelenideElement cancelButton = $("#cancel");
    private final SelenideElement errorMessage = $("[data-test='error']");

    @Override protected String urlFragment()   { return "checkout-step-one.html"; }
    @Override protected String expectedTitle() { return "Checkout: Your Information"; }

    @Step("Fill customer information")
    public CheckoutInfoPage fillForm(CheckoutInfo info) {
        firstNameInput.setValue(info.firstName());
        lastNameInput.setValue(info.lastName());
        postalCodeInput.setValue(info.postalCode());
        return this;
    }

    @Step("Continue to overview")
    public CheckoutOverviewPage continueToOverview() {
        continueButton.click();
        return new CheckoutOverviewPage().shouldBeOpened();
    }

    @Step("Continue expecting a validation error")
    public CheckoutInfoPage continueExpectingError() {
        continueButton.click();
        return this;
    }

    @Step("Verify checkout error: '{expected}'")
    public CheckoutInfoPage shouldShowError(String expected) {
        errorMessage.shouldBe(visible).shouldHave(text(expected));
        return this;
    }

    @Step("Cancel checkout")
    public CartPage cancel() {
        cancelButton.click();
        return new CartPage().shouldBeOpened();
    }
}