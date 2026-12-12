package com.portfolio.driver;

import com.portfolio.config.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DriverFactoryTest {

    @BeforeMethod
    public void setUp() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @Test
    public void openSauceDemoHomePage() {
        DriverFactory.getDriver().get(ConfigReader.get("ui.base.url"));
        Assert.assertEquals(DriverFactory.getDriver().getTitle(), "Swag Labs");
    }
}
