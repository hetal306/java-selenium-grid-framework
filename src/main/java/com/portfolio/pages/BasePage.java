package com.portfolio.pages;

import com.portfolio.config.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    @Step("type text into {locator}")
    protected void type(By locator, String text) {
        onElement(ExpectedConditions.visibilityOfElementLocated(locator), element -> {
            element.clear();
            element.sendKeys(text);
            return true;
        });
    }

    @Step("click {locator}")
    protected void click(By locator) {
        onElement(ExpectedConditions.elementToBeClickable(locator), element -> {
            element.click();
            return true;
        });
    }

    @Step("get text {locator}")
    protected String getText(By locator) {
        return onElement(ExpectedConditions.visibilityOfElementLocated(locator), WebElement::getText);
    }

    @Step("get texts {locator}")
    protected List<String> getTexts(By locator) {
        return onElement(ExpectedConditions.visibilityOfElementLocated(locator),
                first -> driver.findElements(locator).stream().map(WebElement::getText).toList());
    }

    /**
     * Finds the element and uses it in the same wait. The shop re-renders after a click, so an element can go
     * stale between finding and using it; the wait then looks it up again instead of failing the test.
     */
    private <T> T onElement(ExpectedCondition<WebElement> condition, Function<WebElement, T> action) {
        return wait.until(new ExpectedCondition<T>() {
            @Override
            public T apply(WebDriver webDriver) {
                try {
                    WebElement element = condition.apply(webDriver);
                    return element == null ? null : action.apply(element);
                } catch (StaleElementReferenceException e) {
                    return null;
                }
            }

            @Override
            public String toString() {
                return condition.toString();
            }
        });
    }
}
