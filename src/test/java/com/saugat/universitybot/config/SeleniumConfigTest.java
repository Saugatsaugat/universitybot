package com.saugat.universitybot.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeleniumConfigTest {

    private SeleniumConfig config;
    private CrawlProperties props;

    @BeforeEach
    void setUp() {
        props = mock(CrawlProperties.class);
        config = new SeleniumConfig(props);
    }

    @Test
    void testConstructor() {
        assertNotNull(config);
    }

    @Test
    void testWebDriverBeanReturnsWebDriver() {
        when(props.isHeadless()).thenReturn(true);
        when(props.getUserAgent()).thenReturn("TestBot/1.0");
        
        CrawlProperties.Selenium selenium = mock(CrawlProperties.Selenium.class);
        when(selenium.getWindowWidth()).thenReturn(1920);
        when(selenium.getWindowHeight()).thenReturn(1080);
        when(selenium.getPageLoadStrategy()).thenReturn("eager");
        when(selenium.getPageLoadTimeoutSec()).thenReturn(30);
        when(selenium.getScriptTimeoutSec()).thenReturn(20);
        
        when(props.getSelenium()).thenReturn(selenium);

        WebDriver driver = config.webDriver();

        assertNotNull(driver);
        
        driver.quit();
    }

    @Test
    void testWebDriverBeanWithHeadlessMode() {
        when(props.isHeadless()).thenReturn(true);
        when(props.getUserAgent()).thenReturn("TestBot/1.0");
        
        CrawlProperties.Selenium selenium = mock(CrawlProperties.Selenium.class);
        when(selenium.getWindowWidth()).thenReturn(1920);
        when(selenium.getWindowHeight()).thenReturn(1080);
        when(selenium.getPageLoadStrategy()).thenReturn("eager");
        when(selenium.getPageLoadTimeoutSec()).thenReturn(30);
        when(selenium.getScriptTimeoutSec()).thenReturn(20);
        
        when(props.getSelenium()).thenReturn(selenium);

        WebDriver driver = config.webDriver();

        assertNotNull(driver);
        
        driver.quit();
    }

    @Test
    void testWebDriverBeanWithNonHeadlessMode() {
        when(props.isHeadless()).thenReturn(false);
        when(props.getUserAgent()).thenReturn("TestBot/1.0");
        
        CrawlProperties.Selenium selenium = mock(CrawlProperties.Selenium.class);
        when(selenium.getWindowWidth()).thenReturn(1920);
        when(selenium.getWindowHeight()).thenReturn(1080);
        when(selenium.getPageLoadStrategy()).thenReturn("normal");
        when(selenium.getPageLoadTimeoutSec()).thenReturn(30);
        when(selenium.getScriptTimeoutSec()).thenReturn(20);
        
        when(props.getSelenium()).thenReturn(selenium);

        WebDriver driver = config.webDriver();

        assertNotNull(driver);
        
        driver.quit();
    }
}
