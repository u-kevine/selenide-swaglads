package com.swaglabs.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.swaglabs.data.SortOption;
import com.swaglabs.utils.PriceUtils;
import io.qameta.allure.Step;

import java.math.BigDecimal;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class InventoryPage extends BasePage<InventoryPage> {

    private final ElementsCollection itemNames = $$(".inventory_item_name");
    private final ElementsCollection itemPrices = $$(".inventory_item_price");
    private final SelenideElement sortDropdown = $(".product_sort_container");

    @Override protected String urlFragment()   { return "inventory.html"; }
    @Override protected String expectedTitle() { return "Products"; }

    public ElementsCollection productNames()  { return itemNames; }
    public ElementsCollection productPrices() { return itemPrices; }

    public SelenideElement productCard(String productName) {
        return itemNames.findBy(exactText(productName)).closest(".inventory_item");
    }

    public SelenideElement cartButtonOf(String productName) {
        return productCard(productName).$("button");
    }

    @Step("Add '{productName}' to cart")
    public InventoryPage addToCart(String productName) {
        cartButtonOf(productName).shouldHave(text("Add to cart")).click();
        cartButtonOf(productName).shouldHave(text("Remove"));
        return this;
    }

    @Step("Add products to cart: {productNames}")
    public InventoryPage addToCart(List<String> productNames) {
        productNames.forEach(this::addToCart);
        return this;
    }

    @Step("Remove '{productName}' from cart on the inventory page")
    public InventoryPage removeFromCart(String productName) {
        cartButtonOf(productName).shouldHave(text("Remove")).click();
        cartButtonOf(productName).shouldHave(text("Add to cart"));
        return this;
    }

    @Step("Open details of '{productName}'")
    public ProductDetailsPage openProduct(String productName) {
        itemNames.findBy(exactText(productName)).click();
        return new ProductDetailsPage().shouldBeOpened();
    }

    @Step("Sort products by {option}")
    public InventoryPage sortBy(SortOption option) {
        sortDropdown.selectOptionByValue(option.value());
        return this;
    }

    @Step("Search products by keyword '{keyword}'")
    public List<String> searchProducts(String keyword) {
        itemNames.shouldHave(sizeGreaterThan(0));     // wait for the list to load
        return itemNames.filterBy(text(keyword)).texts();
    }

    public BigDecimal priceOf(String productName) {
        return PriceUtils.parse(productCard(productName).$(".inventory_item_price").getText());
    }

    public String descriptionOf(String productName) {
        return productCard(productName).$(".inventory_item_desc").getText();
    }
}