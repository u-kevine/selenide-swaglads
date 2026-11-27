package com.swaglabs.pages;

import com.codeborne.selenide.SelenideElement;
import com.swaglabs.components.HeaderComponent;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

public class ProductDetailsPage {

    private final SelenideElement name = $(".inventory_details_name");
    private final SelenideElement description = $(".inventory_details_desc");
    private final SelenideElement price = $(".inventory_details_price");
    private final SelenideElement image = $(".inventory_details_img");
    private final SelenideElement addToCartButton = $("#add-to-cart");
    private final SelenideElement removeButton = $("#remove");
    private final SelenideElement backButton = $("#back-to-products");
    private final HeaderComponent header = new HeaderComponent();

    @Step("Verify product details page is opened")
    public ProductDetailsPage shouldBeOpened() {
        webdriver().shouldHave(urlContaining("inventory-item.html"));
        name.shouldBe(visible);
        return this;
    }

    @Step("Add product to cart from details page")
    public ProductDetailsPage addToCart() {
        addToCartButton.click();
        removeButton.shouldBe(visible);
        return this;
    }

    @Step("Go back to products")
    public InventoryPage backToProducts() {
        backButton.click();
        return new InventoryPage().shouldBeOpened();
    }

    public SelenideElement name()        { return name; }
    public SelenideElement description() { return description; }
    public SelenideElement price()       { return price; }
    public SelenideElement image()       { return image; }
    public HeaderComponent header()      { return header; }
}