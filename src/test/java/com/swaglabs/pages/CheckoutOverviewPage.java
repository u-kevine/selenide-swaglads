package com.swaglabs.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.swaglabs.utils.PriceUtils;
import io.qameta.allure.Step;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class CheckoutOverviewPage extends BasePage<CheckoutOverviewPage> {

    private final ElementsCollection itemNames = $$(".cart_item .inventory_item_name");
    private final SelenideElement subtotalLabel = $(".summary_subtotal_label");
    private final SelenideElement taxLabel = $(".summary_tax_label");
    private final SelenideElement totalLabel = $(".summary_total_label");
    private final SelenideElement finishButton = $("#finish");
    private final SelenideElement cancelButton = $("#cancel");

    @Override protected String urlFragment()   { return "checkout-step-two.html"; }
    @Override protected String expectedTitle() { return "Checkout: Overview"; }

    public ElementsCollection itemNames() { return itemNames; }
    public BigDecimal itemTotal() { return PriceUtils.parse(subtotalLabel.shouldBe(visible).getText()); }
    public BigDecimal tax()       { return PriceUtils.parse(taxLabel.shouldBe(visible).getText()); }
    public BigDecimal total()     { return PriceUtils.parse(totalLabel.shouldBe(visible).getText()); }

    @Step("Finish order")
    public CheckoutCompletePage finish() {
        finishButton.click();
        return new CheckoutCompletePage().shouldBeOpened();
    }

    @Step("Cancel on overview")
    public InventoryPage cancel() {
        cancelButton.click();
        return new InventoryPage().shouldBeOpened();
    }
}