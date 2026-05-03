package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class AccountDashboardPage extends BasePage {

    @FindBy(css = "div.page-title h1")
    private WebElement pageTitle;

    @FindBy(css = "div.welcome-msg strong")
    private WebElement welcomeMessage;

    public AccountDashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify account dashboard is loaded")
    public boolean isOnDashboard() {
        try {
            return wait.waitForVisible(pageTitle).isDisplayed()
                    && getCurrentUrl().contains("/customer/account");
        } catch (Exception e) {
            return false;
        }
    }

    public String getWelcomeMessageText() {
        return wait.waitForVisible(welcomeMessage).getText();
    }
}
