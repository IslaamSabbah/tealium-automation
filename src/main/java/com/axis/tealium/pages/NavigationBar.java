package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class NavigationBar extends BasePage {

    @FindBy(css = "a.level0.has-children[href*='accessories']")
    private WebElement accessoriesLink;

    // Shoes link is a level-1 child that only appears after hovering Accessories
    private static final By SHOES_LINK = By.xpath(
        "//a[contains(@href,'shoes') and contains(@class,'level1')]"
    );

    public NavigationBar(WebDriver driver) {
        super(driver);
    }

    @Step("Navigate to Accessories > Shoes")
    public ShoesPage navigateToShoes() {
        wait.waitForVisible(accessoriesLink);
        hoverOver(accessoriesLink);
        wait.waitForClickable(SHOES_LINK).click();
        return new ShoesPage(driver);
    }

    // We verify the dropdown is open by checking that the Shoes child link is reachable —
    // if you can click it, the dropdown is clearly visible
    @Step("Verify Accessories dropdown opens on hover")
    public boolean isAccessoriesDropdownVisible() {
        try {
            wait.waitForVisible(accessoriesLink);
            hoverOver(accessoriesLink);
            return wait.waitForClickable(SHOES_LINK).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
