package com.swaglabs.tests.regression;

import com.swaglabs.data.InvalidCheckoutCase;
import com.swaglabs.data.TestData;
import com.swaglabs.pages.CheckoutCompletePage;
import com.swaglabs.pages.CheckoutInfoPage;
import com.swaglabs.pages.CheckoutOverviewPage;
import com.swaglabs.pages.InventoryPage;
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
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.exactTexts;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;

@Epic("Swag Labs")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @DataProvider(name = "orders")
    public Object[][] orders() {
        return new Object[][]{
                {List.of(BACKPACK)},
                {List.of(BACKPACK, BIKE_LIGHT)},
                {List.of("Sauce Labs Fleece Jacket", "Sauce Labs Onesie", "Test.allTheThings() T-Shirt (Red)")}
        };
    }

    @Test(groups = "regression", dataProvider = "orders", description = "End-to-end checkout with correct totals")
    @Story("Place order")
    @Severity(SeverityLevel.BLOCKER)
    public void completeCheckout(List<String> products) {
        CheckoutOverviewPage overview = loginAsStandardUser()
                .addToCart(products)
                .header().openCart()
                .checkout()
                .fillForm(TestData.randomCustomer())
                .continueToOverview();

        overview.itemNames().shouldHave(exactTexts(products));

        BigDecimal expectedSubtotal = TestData.totalPrice(products);
        BigDecimal expectedTax = PriceUtils.taxFor(expectedSubtotal);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(overview.itemTotal(), expectedSubtotal, "Item total");
        soft.assertEquals(overview.tax(), expectedTax, "Tax (8%)");
        soft.assertEquals(overview.total(), expectedSubtotal.add(expectedTax), "Order total");
        soft.assertAll();

        CheckoutCompletePage complete = overview.finish();
        complete.completeHeader().shouldHave(exactText("Thank you for your order!"));
        complete.completeText().shouldBe(visible);
        complete.header().shouldHaveCartCount(0);

        complete.backHome().header().shouldHaveCartCount(0);
    }

    @DataProvider(name = "invalidCheckouts")
    public Object[][] invalidCheckouts() {
        return TestData.invalidCheckouts().stream().map(c -> new Object[]{c}).toArray(Object[][]::new);
    }

    @Test(groups = "regression", dataProvider = "invalidCheckouts", description = "Customer form validates required fields")
    @Story("Checkout validation")
    @Severity(SeverityLevel.CRITICAL)
    public void checkoutFormValidation(InvalidCheckoutCase testCase) {
        loginAsStandardUser()
                .addToCart(BACKPACK)
                .header().openCart()
                .checkout()
                .fillForm(testCase.info())
                .continueExpectingError()
                .shouldShowError(testCase.expectedError())
                .shouldBeOpened();   // still on step one
    }

    @Test(groups = "regression", description = "Cancel on the information step returns to the cart")
    @Story("Cancel checkout")
    @Severity(SeverityLevel.NORMAL)
    public void cancelOnInformationStep() {
        CheckoutInfoPage info = loginAsStandardUser().addToCart(BACKPACK).header().openCart().checkout();

        info.cancel().itemNames().shouldHave(exactTexts(BACKPACK));
    }

    @Test(groups = "regression", description = "Cancel on the overview step keeps the cart")
    @Story("Cancel checkout")
    @Severity(SeverityLevel.NORMAL)
    public void cancelOnOverviewStep() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(List.of(BACKPACK, BIKE_LIGHT))
                .header().openCart()
                .checkout()
                .fillForm(TestData.defaultCustomer())
                .continueToOverview()
                .cancel();

        inventory.header().shouldHaveCartCount(2);
    }
}