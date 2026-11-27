package com.swaglabs.components;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.SelenideElement;
import com.swaglabs.pages.CartPage;
import com.swaglabs.pages.LoginPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class HeaderComponent {

    private final SelenideElement cartBadge = $(".shopping_cart_badge");
    private final SelenideElement cartLink = $(".shopping_cart_link");
    private final SelenideElement menuButton = $("#react-burger-menu-btn");
    private final SelenideElement closeMenuButton = $("#react-burger-cross-btn");
    private final SelenideElement logoutLink = $("#logout_sidebar_link");
    private final SelenideElement resetAppStateLink = $("#reset_sidebar_link");

    @Step("Verify cart badge shows {expected}")
    public HeaderComponent shouldHaveCartCount(int expected) {
        if (expected == 0) {
            cartBadge.shouldNot(exist);               // badge disappears when the cart is empty
        } else {
            cartBadge.shouldHave(exactText(String.valueOf(expected)));
        }
        return this;
    }

    @Step("Open cart")
    public CartPage openCart() {
        cartLink.click();
        return new CartPage().shouldBeOpened();
    }

    @Step("Log out")
    public LoginPage logout() {
        menuButton.shouldBe(visible).click();
        logoutLink.shouldBe(visible).click(ClickOptions.usingJavaScript());
        return new LoginPage().shouldBeOpened();
    }

    @Step("Reset app state")
    public HeaderComponent resetAppState() {
        menuButton.shouldBe(visible).click();
        resetAppStateLink.shouldBe(visible).click(ClickOptions.usingJavaScript());
        closeMenuButton.click(ClickOptions.usingJavaScript());
        return this;
    }
}