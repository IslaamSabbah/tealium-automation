package com.axis.tealium.tests;

import com.axis.tealium.config.ConfigReader;
import com.axis.tealium.pages.AccountDashboardPage;
import com.axis.tealium.pages.LoginPage;
import com.axis.tealium.utils.ExcelReader;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("Tealium Ecommerce")
@Feature("F2 - User Login")
public class LoginTest extends BaseTest {

    private static final String SHEET = "Login";

    private LoginPage openLoginPage() {
        driver.get(ConfigReader.getInstance().getBaseUrl() + "/customer/account/login/");
        return new LoginPage(driver);
    }

    @Test(description = "TC_LOG_001 - Valid login redirects to dashboard")
    @Story("Successful Login")
    @Severity(SeverityLevel.BLOCKER)
    public void testSuccessfulLogin() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_LOG_001");

        AccountDashboardPage dashboard = openLoginPage()
                .enterEmail(data.get("Email"))
                .enterPassword(data.get("Password"))
                .clickLogin();

        Assert.assertTrue(dashboard.isOnDashboard(), "Should land on account dashboard.");
        Assert.assertTrue(driver.getCurrentUrl().contains("/customer/account"),
                "URL should contain /customer/account.");
    }

    @Test(description = "TC_LOG_002 - Wrong password shows error")
    @Story("Failed Login - Wrong Password")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginWithWrongPassword() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_LOG_002");

        LoginPage loginPage = openLoginPage()
                .enterEmail(data.get("Email"))
                .enterPassword(data.get("Password"))
                .clickLoginExpectingFailure();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be shown.");
        Assert.assertTrue(loginPage.getErrorMessageText().toLowerCase().contains("invalid"),
                "Error should mention invalid credentials.");
    }

    @Test(description = "TC_LOG_003 - Unregistered email shows error")
    @Story("Failed Login - Unregistered Email")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginWithUnregisteredEmail() {
        Map<String, String> data = ExcelReader.getRowByKey(
                ConfigReader.getInstance().getTestDataFile(), SHEET, "TC_ID", "TC_LOG_003");

        LoginPage loginPage = openLoginPage()
                .enterEmail(data.get("Email"))
                .enterPassword(data.get("Password"))
                .clickLoginExpectingFailure();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message should be shown.");
    }
}
