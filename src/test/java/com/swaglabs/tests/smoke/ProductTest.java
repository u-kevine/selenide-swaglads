package com.swaglabs.tests.smoke;

import com.swaglabs.data.Product;
import com.swaglabs.data.SortOption;
import com.swaglabs.data.TestData;
import com.swaglabs.pages.InventoryPage;
import com.swaglabs.pages.ProductDetailsPage;
import com.swaglabs.tests.BaseTest;
import com.swaglabs.utils.PriceUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static com.codeborne.selenide.CollectionCondition.exactTexts;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static org.testng.Assert.assertEquals;

@Epic("Swag Labs")
@Feature("Products")
public class ProductTest extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";

    @Test(groups = "smoke", description = "Inventory lists the full catalog with correct prices")
    @Story("Product listing")
    @Severity(SeverityLevel.BLOCKER)
    public void inventoryShowsFullCatalog() {
        InventoryPage inventory = loginAsStandardUser();
        List<Product> catalog = TestData.catalog();

        inventory.productNames().shouldHave(size(catalog.size()));   // hard

        SoftAssert soft = new SoftAssert();                           // soft
        for (Product product : catalog) {
            soft.assertTrue(inventory.productCard(product.name()).exists(), "Listed: " + product.name());
            soft.assertEquals(inventory.priceOf(product.name()), product.price(), "Price of " + product.name());
        }
        soft.assertAll();
    }

    @Test(groups = "smoke", description = "Sort by name Z to A")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortByNameDescending() {
        List<String> expected = TestData.catalog().stream()
                .map(Product::name).sorted(Comparator.reverseOrder()).toList();

        loginAsStandardUser()
                .sortBy(SortOption.NAME_Z_TO_A)
                .productNames().shouldHave(exactTexts(expected));
    }

    @Test(groups = "smoke", description = "Sort by price low to high")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortByPriceAscending() {
        loginAsStandardUser()
                .sortBy(SortOption.PRICE_LOW_TO_HIGH)
                .productPrices().shouldHave(exactTexts(expectedPrices(Comparator.naturalOrder())));
    }

    @Test(groups = "smoke", description = "Sort by price high to low")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortByPriceDescending() {
        loginAsStandardUser()
                .sortBy(SortOption.PRICE_HIGH_TO_LOW)
                .productPrices().shouldHave(exactTexts(expectedPrices(Comparator.reverseOrder())));
    }

    @DataProvider(name = "searchKeywords")
    public Object[][] searchKeywords() {
        return new Object[][]{{"T-Shirt"}, {"Sauce Labs"}, {"jacket"}, {"Onesie"}};
    }

    @Test(groups = "smoke", dataProvider = "searchKeywords", description = "Product search by keyword")
    @Story("Product search")
    @Severity(SeverityLevel.NORMAL)
    public void searchProductsByKeyword(String keyword) {
        List<String> expected = TestData.catalog().stream()
                .map(Product::name)
                .filter(n -> n.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT)))
                .toList();

        List<String> found = loginAsStandardUser().searchProducts(keyword);

        assertEquals(found, expected, "Products matching '" + keyword + "'");
    }

    @Test(groups = "smoke", description = "Product details page matches the inventory card")
    @Story("Product details")
    @Severity(SeverityLevel.CRITICAL)
    public void productDetailsMatchInventoryCard() {
        InventoryPage inventory = loginAsStandardUser();
        String cardDescription = inventory.descriptionOf(BACKPACK);
        BigDecimal cardPrice = inventory.priceOf(BACKPACK);

        ProductDetailsPage details = inventory.openProduct(BACKPACK);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(details.name().getText(), BACKPACK, "Name");
        soft.assertEquals(details.description().getText(), cardDescription, "Description");
        soft.assertEquals(PriceUtils.parse(details.price().getText()), cardPrice, "Price");
        soft.assertTrue(details.image().is(visible), "Image is displayed");
        soft.assertAll();
    }

    @Test(groups = "smoke", description = "Add to cart from the product details page")
    @Story("Product details")
    @Severity(SeverityLevel.CRITICAL)
    public void addToCartFromDetailsPage() {
        ProductDetailsPage details = loginAsStandardUser().openProduct(BACKPACK).addToCart();
        details.header().shouldHaveCartCount(1);

        details.backToProducts().cartButtonOf(BACKPACK).shouldHave(text("Remove"));
    }

    private List<String> expectedPrices(Comparator<BigDecimal> order) {
        return TestData.catalog().stream()
                .map(Product::price).sorted(order)
                .map(p -> "$" + p.toPlainString())
                .toList();
    }
}