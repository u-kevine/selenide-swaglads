package com.swaglabs.tests.regression;

import com.swaglabs.data.Product;
import com.swaglabs.data.TestData;
import com.swaglabs.pages.CartPage;
import com.swaglabs.pages.InventoryPage;
import com.swaglabs.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.exactTexts;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;

@Epic("Swag Labs")
@Feature("Cart")
public class CartTest extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    private static final String ONESIE = "Sauce Labs Onesie";

    @Test(groups = "regression", description = "Cart badge counts every added product")
    @Story("Add to cart")
    @Severity(SeverityLevel.CRITICAL)
    public void badgeCountsAddedProducts() {
        InventoryPage inventory = loginAsStandardUser();

        inventory.addToCart(BACKPACK).header().shouldHaveCartCount(1);
        inventory.addToCart(BIKE_LIGHT).header().shouldHaveCartCount(2);
        inventory.addToCart(ONESIE).header().shouldHaveCartCount(3);
    }

    @Test(groups = "regression", description = "Cart lists added products with price and quantity")
    @Story("Cart contents")
    @Severity(SeverityLevel.CRITICAL)
    public void cartListsAddedProducts() {
        List<String> products = List.of(BACKPACK, BIKE_LIGHT);

        CartPage cart = loginAsStandardUser().addToCart(products).header().openCart();

        cart.itemNames().shouldHave(exactTexts(products));
        cart.itemPrices().shouldHave(exactTexts(
                products.stream().map(TestData::product).map(Product::displayPrice).toList()));
        cart.quantities().shouldHave(exactTexts("1", "1"));
    }

    @Test(groups = "regression", description = "Product can be removed from the cart page")
    @Story("Remove from cart")
    @Severity(SeverityLevel.CRITICAL)
    public void removeProductFromCartPage() {
        CartPage cart = loginAsStandardUser()
                .addToCart(List.of(BACKPACK, BIKE_LIGHT))
                .header().openCart()
                .removeItem(BACKPACK);

        cart.itemNames().shouldHave(exactTexts(BIKE_LIGHT));
        cart.header().shouldHaveCartCount(1);
    }

    @Test(groups = "regression", description = "Product can be removed from the inventory page")
    @Story("Remove from cart")
    @Severity(SeverityLevel.NORMAL)
    public void removeProductFromInventoryPage() {
        InventoryPage inventory = loginAsStandardUser().addToCart(BACKPACK).removeFromCart(BACKPACK);

        inventory.header().shouldHaveCartCount(0);
        inventory.cartButtonOf(BACKPACK).shouldHave(text("Add to cart"));
    }

    @Test(groups = "regression", description = "Cart keeps its contents while the user keeps shopping")
    @Story("Cart contents")
    @Severity(SeverityLevel.NORMAL)
    public void cartPersistsWhileShopping() {
        CartPage cart = loginAsStandardUser()
                .addToCart(BACKPACK)
                .header().openCart()
                .continueShopping()
                .addToCart(ONESIE)
                .header().openCart();

        cart.itemNames().shouldHave(exactTexts(BACKPACK, ONESIE));
    }

    @Test(groups = "regression", description = "Cart is empty for a new session")
    @Story("Cart contents")
    @Severity(SeverityLevel.MINOR)
    public void emptyCartForNewSession() {
        CartPage cart = loginAsStandardUser().header().openCart();

        cart.items().shouldHave(size(0));
        cart.header().shouldHaveCartCount(0);
    }

    @Test(groups = "regression", description = "'Reset App State' empties the cart")
    @Story("Remove from cart")
    @Severity(SeverityLevel.NORMAL)
    public void resetAppStateClearsCart() {
        InventoryPage inventory = loginAsStandardUser().addToCart(List.of(BACKPACK, BIKE_LIGHT));

        inventory.header().resetAppState().shouldHaveCartCount(0);
        inventory.header().openCart().items().shouldHave(size(0));
    }
}