package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ShoesPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(ShoesPage.class);

    @FindBy(css = "div.page-title.category-title h1")
    private WebElement pageHeader;

    // The sort dropdown has no id — matched by title attribute
    @FindBy(css = "div.sort-by select[title='Sort By']")
    private WebElement sortBySelect;

    @FindBy(css = "h2.product-name a")
    private List<WebElement> productLinks;

    // Scoped to the product grid only — the sidebar also contains span.price elements
    // for price range filters which would break the sort order check
    @FindBy(css = "ul.products-grid li.item span.regular-price span.price")
    private List<WebElement> productPrices;

    public ShoesPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Shoes page is loaded")
    public boolean isOnShoesPage() {
        try { return wait.waitForVisible(pageHeader).getText().trim().equalsIgnoreCase("Shoes"); }
        catch (Exception e) { return false; }
    }

    @Step("Sort by price: low to high")
    public ShoesPage sortByPriceLowToHigh() {
        wait.waitForVisible(sortBySelect);
        new Select(sortBySelect).selectByVisibleText("Price");
        wait.waitForVisible(pageHeader);
        dismissNoticeBanner();
        return this;
    }

    @Step("Verify prices are in ascending order")
    public boolean areSortedByPriceAscending() {
        wait.waitForVisible(productLinks.get(0));

        List<Double> prices = productPrices.stream()
                .map(el -> el.getText().replace("$", "").replace(",", "").trim())
                .filter(s -> !s.isEmpty())
                .map(Double::parseDouble)
                .toList();

        log.info("Prices found: {}", prices);
        if (prices.isEmpty()) return false;

        for (int i = 0; i < prices.size() - 1; i++) {
            if (prices.get(i) > prices.get(i + 1)) return false;
        }
        return true;
    }

    @Step("Open product: {productName}")
    public ProductDetailPage clickProduct(String productName) {
        wait.waitForVisible(productLinks.get(0));
        WebElement link = productLinks.stream()
                .filter(el -> el.getText().trim().equalsIgnoreCase(productName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                    "Product not found: '" + productName + "'. On page: "
                    + productLinks.stream().map(e -> e.getText().trim()).toList()
                ));

        // The fixed orange banner sits over anchor links near the bottom of the page.
        // Extracting the href and navigating directly is more reliable than trying to click through it.
        String href = link.getAttribute("href");
        log.info("Opening product: {}", href);
        driver.get(href);
        dismissNoticeBanner();
        return new ProductDetailPage(driver);
    }
}
