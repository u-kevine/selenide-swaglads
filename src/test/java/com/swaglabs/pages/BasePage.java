package com.swaglabs.pages;

import com.codeborne.selenide.SelenideElement;
import com.swaglabs.components.HeaderComponent;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

public abstract class BasePage<T extends BasePage<T>> {

    protected final SelenideElement pageTitle = $(".title");
    private final HeaderComponent header = new HeaderComponent();

    protected abstract String urlFragment();     // e.g. "cart.html"
    protected abstract String expectedTitle();   // e.g. "Your Cart"

    @SuppressWarnings("unchecked")
    @Step("Verify page is opened")
    public T shouldBeOpened() {
        webdriver().shouldHave(urlContaining(urlFragment()));
        pageTitle.shouldHave(exactText(expectedTitle()));
        return (T) this;
    }

    public HeaderComponent header() {
        return header;
    }
}