package com.axis.tealium.tests;

import com.axis.tealium.config.ConfigReader;
import com.axis.tealium.utils.DriverFactory;
import com.axis.tealium.utils.ScreenshotUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;
    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    @BeforeMethod
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        driver.get(ConfigReader.getInstance().getBaseUrl());
        handlePrivacyConsent();
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            ScreenshotUtils.attachScreenshot(driver, "Failure - " + result.getName());
        }
        DriverFactory.quitDriver();
    }

    // The site shows a privacy consent modal on first load. We opt out and submit
    // so the preference is stored in a session cookie and the modal doesn't block tests.
    private void handlePrivacyConsent() {
        try {
            WebElement optOut = driver.findElement(By.id("privacy_pref_optout"));
            if (!optOut.isDisplayed()) return;
            if (!optOut.isSelected()) optOut.click();
            driver.findElement(By.id("consent_prompt_submit")).click();
            log.info("Privacy consent handled.");
        } catch (Exception e) {
            log.debug("No consent banner found.");
        }
    }
}
