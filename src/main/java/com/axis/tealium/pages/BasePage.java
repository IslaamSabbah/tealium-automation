package com.axis.tealium.pages;

import com.axis.tealium.utils.WaitUtils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;

// Parent class for all page objects. Holds shared driver utilities so individual
// pages don't each have to reimplement scrolling, JS clicks, hovers, etc.
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    // The orange training notice bar sits fixed at the bottom of every page (z-index: 999999).
    // It reappears on every navigation so we hide it via JS before interacting with anything
    // near the bottom of the page — buttons, links, form fields.
    protected void dismissNoticeBanner() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                "var el = document.getElementById('notice-container');" +
                "if (el) el.style.display = 'none';"
            );
        } catch (Exception ignored) {}
    }

    protected void hoverOver(WebElement element) {
        wait.waitForVisible(element);
        actions.moveToElement(element).perform();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
