package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ProductDetailPage extends BasePage {

    @FindBy(css = "div.product-img-box div.product-name h1")
    private WebElement productTitle;

    @FindBy(id = "configurable_swatch_color")
    private WebElement colorSwatchList;

    @FindBy(id = "configurable_swatch_shoe_size")
    private WebElement sizeSwatchList;

    @FindBy(css = "li.success-msg span")
    private WebElement cartSuccessMessage;

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public boolean isOnProductPage(String expectedName) {
        try {
            dismissNoticeBanner();
            return wait.waitForVisible(productTitle).getText().trim().equalsIgnoreCase(expectedName);
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Select color: {color}")
    public ProductDetailPage selectColor(String color) {
        dismissNoticeBanner();
        wait.waitForVisible(colorSwatchList);
        WebElement swatch = colorSwatchList.findElements(By.cssSelector("li a.swatch-link"))
                .stream().filter(el -> color.equalsIgnoreCase(el.getAttribute("title")))
                .findFirst().orElseThrow(() -> new RuntimeException("Color not found: " + color));
        scrollIntoView(swatch);
        jsClick(swatch);
        setHiddenSelectByLabel("attribute92", color);
        return this;
    }

    @Step("Select size: {size}")
    public ProductDetailPage selectSize(String size) {
        dismissNoticeBanner();
        wait.waitForVisible(sizeSwatchList);
        WebElement swatch = sizeSwatchList.findElements(By.cssSelector("li a.swatch-link"))
                .stream().filter(el -> size.equalsIgnoreCase(el.getAttribute("title")))
                .findFirst().orElseThrow(() -> new RuntimeException("Size not found: " + size));
        scrollIntoView(swatch);
        jsClick(swatch);
        setHiddenSelectByLabel("attribute186", size);
        return this;
    }

    public boolean isColorSelected(String color) {
        try {
            return !colorSwatchList.findElements(By.cssSelector("li.selected a.swatch-link"))
                    .stream().filter(el -> color.equalsIgnoreCase(el.getAttribute("title")))
                    .toList().isEmpty();
        } catch (Exception e) { return false; }
    }

    public boolean isSizeSelected(String size) {
        try {
            return !sizeSwatchList.findElements(By.cssSelector("li.selected a.swatch-link"))
                    .stream().filter(el -> size.equalsIgnoreCase(el.getAttribute("title")))
                    .toList().isEmpty();
        } catch (Exception e) { return false; }
    }

    @Step("Add to Cart")
    public ProductDetailPage clickAddToCart() {
        dismissNoticeBanner();
        WebElement btn = driver.findElement(By.cssSelector("button.btn-cart"));
        scrollIntoView(btn);
        dismissNoticeBanner();
        ((JavascriptExecutor) driver).executeScript(
            "productAddToCartForm.submit(arguments[0]);", btn
        );
        return this;
    }

    public boolean isCartConfirmationDisplayed() {
        try { return wait.waitForVisible(By.cssSelector("li.success-msg span")).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public String getCartConfirmationMessage() {
        return wait.waitForVisible(By.cssSelector("li.success-msg span")).getText().trim();
    }

    private void setHiddenSelectByLabel(String selectId, String label) {
        ((JavascriptExecutor) driver).executeScript(
            "var sel = document.getElementById(arguments[0]);" +
            "if (!sel) return;" +
            "for (var i = 0; i < sel.options.length; i++) {" +
            "  var lbl = sel.options[i].getAttribute('data-label');" +
            "  if (lbl && lbl.toLowerCase() === arguments[1].toLowerCase()) {" +
            "    sel.value = sel.options[i].value;" +
            "    sel.dispatchEvent(new Event('change'));" +
            "    break;" +
            "  }" +
            "}",
            selectId, label
        );
    }
}
