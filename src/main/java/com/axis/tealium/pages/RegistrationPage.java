package com.axis.tealium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class RegistrationPage extends BasePage {

    @FindBy(id = "firstname")         private WebElement firstNameField;
    @FindBy(id = "lastname")          private WebElement lastNameField;
    @FindBy(id = "email_address")     private WebElement emailField;
    @FindBy(id = "password")          private WebElement passwordField;
    @FindBy(id = "confirmation")      private WebElement confirmPasswordField;

    @FindBy(css = "button.button[title='Register']")
    private WebElement registerButton;

    @FindBy(css = "li.success-msg span")
    private WebElement successMessage;

    // Magento JS-injected field errors
    @FindBy(id = "advice-required-entry-firstname")
    private WebElement firstNameError;

    @FindBy(id = "advice-validate-cpassword-confirmation")
    private WebElement passwordMismatchError;

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter first name: {firstName}")
    public RegistrationPage enterFirstName(String firstName) {
        wait.waitForVisible(firstNameField);
        firstNameField.clear();
        firstNameField.sendKeys(firstName);
        return this;
    }

    @Step("Enter last name: {lastName}")
    public RegistrationPage enterLastName(String lastName) {
        lastNameField.clear();
        lastNameField.sendKeys(lastName);
        return this;
    }

    @Step("Enter email: {email}")
    public RegistrationPage enterEmail(String email) {
        emailField.clear();
        emailField.sendKeys(email);
        return this;
    }

    @Step("Enter password")
    public RegistrationPage enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
        return this;
    }

    @Step("Enter confirm password")
    public RegistrationPage enterConfirmPassword(String confirmPassword) {
        confirmPasswordField.clear();
        confirmPasswordField.sendKeys(confirmPassword);
        return this;
    }

    @Step("Click Register")
    public void clickRegister() {
        wait.waitForVisible(registerButton);
        dismissNoticeBanner();
        scrollIntoView(registerButton);
        jsClick(registerButton);
    }

    public boolean isSuccessMessageDisplayed() {
        try { return wait.waitForVisible(successMessage).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    public String getFirstNameErrorText() {
        return wait.waitForVisible(firstNameError).getText();
    }

    // The site validates email format using HTML5 native browser validation, which renders
    // as a browser tooltip rather than a DOM element. We read the field's validity state
    // and message directly via the Constraint Validation API instead.
    @Step("Check email field native validation")
    public boolean isEmailNativeValidationInvalid() {
        Boolean valid = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validity.valid;", emailField);
        return Boolean.FALSE.equals(valid);
    }

    public String getEmailNativeValidationMessage() {
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", emailField);
    }

    public String getPasswordMismatchErrorText() {
        return wait.waitForVisible(passwordMismatchError).getText();
    }
}
