package com.framework.tests.ui;
import com.framework.drivers.DriverFactory;
import com.framework.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
public class LoginTest {
    private WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.getDriver();
    }

    @Test(description = "Verify error message appears for invalid login credentials")
    public void testInvalidLoginShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("wrong@example.com", "WrongPass123!");

        String error = loginPage.getErrorMessage();
        Assert.assertTrue(
                error.toLowerCase().contains("invalid"),
                "Expected invalid login error message, but got: " + error
        );
    }

    @AfterMethod
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
