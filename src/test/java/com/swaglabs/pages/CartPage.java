package com.swaglabs.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class CartPage extends BasePage<CartPage> {

    private final ElementsCollection items = $$(".cart_item");
    private final ElementsCollection itemNames = $$(".cart_item .inventory_item_name");
    private final ElementsCollection itemPrices = $$(".cart_item .inventory_item_price");
    private final ElementsCollection itemQuantities = $$(".cart_item .cart_quantity");
    private final SelenideElement continueShoppingButton = $("#continue-shopping");
    private final SelenideElement checkoutButton = $("#checkout");

    @Override protected String urlFragment()   { return "cart.html"; }
    @Override protected String expectedTitle() { return "Your Cart"; }

    public ElementsCollection items()      { return items; }
    public ElementsCollection itemNames()  { return itemNames; }
    public ElementsCollection itemPrices() { return itemPrices; }
    public ElementsCollection quantities() { return itemQuantities; }

    @Step("Remove '{productName}' from cart")
    public CartPage removeItem(String productName) {
        itemNames.findBy(exactText(productName)).closest(".cart_item").$("button").click();
        return this;
    }

    @Step("Continue shopping")
    public InventoryPage continueShopping() {
        continueShoppingButton.click();
        return new InventoryPage().shouldBeOpened();
    }

    @Step("Proceed to checkout")
    public CheckoutInfoPage checkout() {
        checkoutButton.click();
        return new CheckoutInfoPage().shouldBeOpened();
    }
}