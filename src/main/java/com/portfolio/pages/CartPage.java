package com.portfolio.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CartPage extends BasePage {
    private static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
    private static final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");

    protected CartPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.urlContains("cart.html"));
    }

    public List<String> getItemNames() {
        return getTexts(ITEM_NAMES);
    }

    public CartPage removeItem(String productName) {
        click(By.cssSelector("[data-test='remove-" + productName.toLowerCase().replace(' ', '-') + "']"));
        return this;
    }

    public CheckoutInfoPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutInfoPage(driver);
    }
}
