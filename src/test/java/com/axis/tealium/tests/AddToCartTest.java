package com.axis.tealium.tests;

import com.axis.tealium.config.ConfigReader;
import com.axis.tealium.pages.*;
import com.axis.tealium.utils.ExcelReader;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("Tealium Ecommerce")
@Feature("F3 - Add Product from Accessories to Cart")
public class AddToCartTest extends BaseTest {

    private static final String SHEET = "AddToCart";

    @Test(description = "TC_CART_001 - Login, browse to shoes, sort, select product and add to cart")
    @Story("Add Shoes to Cart")
    @Severity(SeverityLevel.BLOCKER)
    public void testAddShoesToCart() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_CART_001");

        String email       = data.get("Email");
        String password    = data.get("Password");
        String productName = data.get("ProductName");
        String color       = data.get("Color");
        String size        = data.get("Size");

        // Step 1: Login
        driver.get(ConfigReader.getInstance().getBaseUrl() + "/customer/account/login/");
        AccountDashboardPage dashboard = new LoginPage(driver)
                .enterEmail(email)
                .enterPassword(password)
                .clickLogin();

        Assert.assertTrue(dashboard.isOnDashboard(),
                "Step 1: Should be on account dashboard after login.");

        // Step 2: Hover Accessories and verify the dropdown opens
        NavigationBar nav = new NavigationBar(driver);
        Assert.assertTrue(nav.isAccessoriesDropdownVisible(),
                "Step 2: Accessories dropdown should open on hover.");

        // Step 3: Navigate to Shoes subcategory
        ShoesPage shoesPage = nav.navigateToShoes();
        Assert.assertTrue(shoesPage.isOnShoesPage(),
                "Step 3: Should be on the Shoes category page.");

        // Step 4: Sort by price low to high and verify order
        shoesPage.sortByPriceLowToHigh();
        Assert.assertTrue(shoesPage.areSortedByPriceAscending(),
                "Step 4: Products should be sorted by price ascending.");

        // Step 5: Open the target product
        ProductDetailPage productPage = shoesPage.clickProduct(productName);
        Assert.assertTrue(driver.getCurrentUrl().contains("dorian"),
                "Step 5: Should be on the Dorian Perforated Oxford product page.");

        // Step 6: Select colour then size (colour must be selected first in Magento)
        productPage.selectColor(color);
        Assert.assertTrue(productPage.isColorSelected(color),
                "Step 6: Color '" + color + "' should be selected.");

        productPage.selectSize(size);
        Assert.assertTrue(productPage.isSizeSelected(size),
                "Step 6: Size '" + size + "' should be selected.");

        // Step 7: Add to cart and verify confirmation
        productPage.clickAddToCart();
        Assert.assertTrue(productPage.isCartConfirmationDisplayed(),
                "Step 7: Cart confirmation message should appear.");
        Assert.assertTrue(productPage.getCartConfirmationMessage().toLowerCase().contains("added"),
                "Step 7: Confirmation should say the item was added.");
    }
}
