package com.swaglabs.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class CheckoutCompletePage extends BasePage<CheckoutCompletePage> {

    private final SelenideElement completeHeader = $(".complete-header");
    private final SelenideElement completeText = $(".complete-text");
    private final SelenideElement backHomeButton = $("#back-to-products");

    @Override protected String urlFragment()   { return "checkout-complete.html"; }
    @Override protected String expectedTitle() { return "Checkout: Complete!"; }

    public SelenideElement completeHeader() { return completeHeader; }
    public SelenideElement completeText()   { return completeText; }

    @Step("Back to products")
    public InventoryPage backHome() {
        backHomeButton.click();
        return new InventoryPage().shouldBeOpened();
    }
}