package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(id = "pass")
    private WebElement passwordField;

    @FindBy(id = "send2")
    private WebElement loginButton;

    @FindBy(css = "li.error-msg span")
    private WebElement errorMessage;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter email: {email}")
    public LoginPage enterEmail(String email) {
        wait.waitForVisible(emailField);
        emailField.clear();
        emailField.sendKeys(email);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
        return this;
    }

    @Step("Click Login")
    public AccountDashboardPage clickLogin() {
        wait.waitForClickable(loginButton);
        loginButton.click();
        return new AccountDashboardPage(driver);
    }

    @Step("Click Login (expecting failure)")
    public LoginPage clickLoginExpectingFailure() {
        wait.waitForClickable(loginButton);
        loginButton.click();
        return this;
    }

    public boolean isErrorMessageDisplayed() {
        try { return wait.waitForVisible(errorMessage).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public String getErrorMessageText() {
        return wait.waitForVisible(errorMessage).getText();
    }
}
