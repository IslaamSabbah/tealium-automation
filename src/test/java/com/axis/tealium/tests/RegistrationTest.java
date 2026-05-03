package com.axis.tealium.tests;

import com.axis.tealium.config.ConfigReader;
import com.axis.tealium.pages.RegistrationPage;
import com.axis.tealium.utils.ExcelReader;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("Tealium Ecommerce")
@Feature("F1 - User Registration")
public class RegistrationTest extends BaseTest {

    private static final String SHEET = "Registration";

    private RegistrationPage openRegistrationPage() {
        driver.get(ConfigReader.getInstance().getBaseUrl() + "/customer/account/create/");
        return new RegistrationPage(driver);
    }

    @Test(description = "TC_REG_001 - Valid registration redirects to dashboard")
    @Story("Successful Registration")
    @Severity(SeverityLevel.CRITICAL)
    public void testSuccessfulRegistration() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_REG_001");

        openRegistrationPage()
                .enterFirstName(data.get("FirstName"))
                .enterLastName(data.get("LastName"))
                .enterEmail(data.get("Email"))
                .enterPassword(data.get("Password"))
                .enterConfirmPassword(data.get("ConfirmPassword"))
                .clickRegister();

        Assert.assertTrue(driver.getCurrentUrl().contains("/customer/account"),
                "Should redirect to account dashboard after registration.");
    }

    @Test(description = "TC_REG_002 - Empty form submission shows validation errors")
    @Story("Registration Validation - Empty Fields")
    @Severity(SeverityLevel.NORMAL)
    public void testEmptyFormRegistration() {
        RegistrationPage regPage = openRegistrationPage();
        regPage.clickRegister();

        Assert.assertFalse(driver.getCurrentUrl().contains("/customer/account/index"),
                "Should not navigate away on empty form submission.");
        Assert.assertFalse(regPage.getFirstNameErrorText().isEmpty(),
                "First name validation error should be shown.");
    }

    @Test(description = "TC_REG_003 - Invalid email format blocked by browser validation")
    @Story("Registration Validation - Invalid Email")
    @Severity(SeverityLevel.NORMAL)
    public void testInvalidEmailFormatRegistration() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_REG_003");

        RegistrationPage regPage = openRegistrationPage();
        regPage.enterFirstName(data.get("FirstName"))
               .enterLastName(data.get("LastName"))
               .enterEmail(data.get("Email"))
               .enterPassword(data.get("Password"))
               .enterConfirmPassword(data.get("ConfirmPassword"))
               .clickRegister();

        Assert.assertTrue(regPage.isEmailNativeValidationInvalid(),
                "Browser should flag the email field as invalid.");
        Assert.assertFalse(regPage.getEmailNativeValidationMessage().isEmpty(),
                "Browser should provide a validation message for the email field.");
    }

    @Test(description = "TC_REG_004 - Password mismatch shows error")
    @Story("Registration Validation - Password Mismatch")
    @Severity(SeverityLevel.NORMAL)
    public void testPasswordMismatchRegistration() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_REG_004");

        RegistrationPage regPage = openRegistrationPage();
        regPage.enterFirstName(data.get("FirstName"))
               .enterLastName(data.get("LastName"))
               .enterEmail(data.get("Email"))
               .enterPassword(data.get("Password"))
               .enterConfirmPassword(data.get("ConfirmPassword"))
               .clickRegister();

        Assert.assertFalse(regPage.getPasswordMismatchErrorText().isEmpty(),
                "Password mismatch error should be displayed.");
    }
}
