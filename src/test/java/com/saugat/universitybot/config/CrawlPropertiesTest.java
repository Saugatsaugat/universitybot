package com.saugat.universitybot.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationPropertiesBinding;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.mock.env.MockEnvironment;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CrawlPropertiesTest {

    @Test
    void testDefaultValues() {
        CrawlProperties properties = new CrawlProperties();
        
        assertEquals(3, properties.getMaxDepth());
        assertEquals(200, properties.getMaxPages());
        assertEquals(15000, properties.getRequestTimeoutMs());
        assertEquals(1000, properties.getPolitenessDelayMs());
        assertEquals(2, properties.getRetries());
        assertTrue(properties.isHeadless());
        assertEquals("Mozilla/5.0 universitybot/1.0", properties.getUserAgent());
        assertNotNull(properties.getSelenium());
        assertNotNull(properties.getDynamicHints());
    }

    @Test
    void testSeleniumDefaultValues() {
        CrawlProperties.Selenium selenium = new CrawlProperties.Selenium();
        
        assertTrue(selenium.isEnabled());
        assertEquals("chrome", selenium.getBrowser());
        assertEquals(30, selenium.getPageLoadTimeoutSec());
        assertEquals(20, selenium.getScriptTimeoutSec());
        assertEquals(15, selenium.getExplicitWaitSec());
        assertEquals(1440, selenium.getWindowWidth());
        assertEquals(2200, selenium.getWindowHeight());
        assertEquals("eager", selenium.getPageLoadStrategy());
    }

    @Test
    void testDynamicHintsDefaultValues() {
        CrawlProperties.DynamicHints dynamicHints = new CrawlProperties.DynamicHints();
        
        assertEquals(5, dynamicHints.getScriptHeavyThreshold());
        assertNotNull(dynamicHints.getForceSeleniumPatterns());
        assertTrue(dynamicHints.getForceSeleniumPatterns().isEmpty());
    }

    @Test
    void testPropertyBinding() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("crawler.base-url", "https://example.com");
        environment.setProperty("crawler.allowed-domains[0]", "example.com");
        environment.setProperty("crawler.allowed-domains[1]", "sub.example.com");
        environment.setProperty("crawler.max-depth", "5");
        environment.setProperty("crawler.max-pages", "500");
        environment.setProperty("crawler.request-timeout-ms", "30000");
        environment.setProperty("crawler.politeness-delay-ms", "2000");
        environment.setProperty("crawler.retries", "3");
        environment.setProperty("crawler.headless", "false");
        environment.setProperty("crawler.user-agent", "CustomBot/2.0");
        environment.setProperty("crawler.selenium.enabled", "false");
        environment.setProperty("crawler.selenium.browser", "firefox");
        environment.setProperty("crawler.selenium.page-load-timeout-sec", "60");
        environment.setProperty("crawler.selenium.script-timeout-sec", "30");
        environment.setProperty("crawler.selenium.explicit-wait-sec", "20");
        environment.setProperty("crawler.selenium.window-width", "1920");
        environment.setProperty("crawler.selenium.window-height", "1080");
        environment.setProperty("crawler.selenium.page-load-strategy", "normal");
        environment.setProperty("crawler.dynamic-hints.script-heavy-threshold", "10");
        environment.setProperty("crawler.dynamic-hints.force-selenium-patterns[0]", "/dynamic");
        environment.setProperty("crawler.dynamic-hints.force-selenium-patterns[1]", "/spa");

        Binder binder = new Binder(ConfigurationPropertySources.get(environment));
        CrawlProperties properties = binder.bind("crawler", CrawlProperties.class)
                .orElseThrow(() -> new IllegalStateException("Unable to bind properties"));

        assertEquals("https://example.com", properties.getBaseUrl());
        assertEquals(2, properties.getAllowedDomains().size());
        assertTrue(properties.getAllowedDomains().contains("example.com"));
        assertTrue(properties.getAllowedDomains().contains("sub.example.com"));
        assertEquals(5, properties.getMaxDepth());
        assertEquals(500, properties.getMaxPages());
        assertEquals(30000, properties.getRequestTimeoutMs());
        assertEquals(2000, properties.getPolitenessDelayMs());
        assertEquals(3, properties.getRetries());
        assertFalse(properties.isHeadless());
        assertEquals("CustomBot/2.0", properties.getUserAgent());
        
        assertFalse(properties.getSelenium().isEnabled());
        assertEquals("firefox", properties.getSelenium().getBrowser());
        assertEquals(60, properties.getSelenium().getPageLoadTimeoutSec());
        assertEquals(30, properties.getSelenium().getScriptTimeoutSec());
        assertEquals(20, properties.getSelenium().getExplicitWaitSec());
        assertEquals(1920, properties.getSelenium().getWindowWidth());
        assertEquals(1080, properties.getSelenium().getWindowHeight());
        assertEquals("normal", properties.getSelenium().getPageLoadStrategy());
        
        assertEquals(10, properties.getDynamicHints().getScriptHeavyThreshold());
        assertEquals(2, properties.getDynamicHints().getForceSeleniumPatterns().size());
        assertTrue(properties.getDynamicHints().getForceSeleniumPatterns().contains("/dynamic"));
        assertTrue(properties.getDynamicHints().getForceSeleniumPatterns().contains("/spa"));
    }

    @Test
    void testSettersAndGetters() {
        CrawlProperties properties = new CrawlProperties();
        
        properties.setBaseUrl("https://test.com");
        assertEquals("https://test.com", properties.getBaseUrl());
        
        properties.setAllowedDomains(List.of("test.com", "api.test.com"));
        assertEquals(2, properties.getAllowedDomains().size());
        
        properties.setMaxDepth(10);
        assertEquals(10, properties.getMaxDepth());
        
        properties.setMaxPages(1000);
        assertEquals(1000, properties.getMaxPages());
        
        properties.setRequestTimeoutMs(60000);
        assertEquals(60000, properties.getRequestTimeoutMs());
        
        properties.setPolitenessDelayMs(5000);
        assertEquals(5000, properties.getPolitenessDelayMs());
        
        properties.setRetries(5);
        assertEquals(5, properties.getRetries());
        
        properties.setHeadless(false);
        assertFalse(properties.isHeadless());
        
        properties.setUserAgent("TestBot/1.0");
        assertEquals("TestBot/1.0", properties.getUserAgent());
    }

    @Test
    void testSeleniumSettersAndGetters() {
        CrawlProperties.Selenium selenium = new CrawlProperties.Selenium();
        
        selenium.setEnabled(false);
        assertFalse(selenium.isEnabled());
        
        selenium.setBrowser("edge");
        assertEquals("edge", selenium.getBrowser());
        
        selenium.setPageLoadTimeoutSec(45);
        assertEquals(45, selenium.getPageLoadTimeoutSec());
        
        selenium.setScriptTimeoutSec(25);
        assertEquals(25, selenium.getScriptTimeoutSec());
        
        selenium.setExplicitWaitSec(10);
        assertEquals(10, selenium.getExplicitWaitSec());
        
        selenium.setWindowWidth(2560);
        assertEquals(2560, selenium.getWindowWidth());
        
        selenium.setWindowHeight(1440);
        assertEquals(1440, selenium.getWindowHeight());
        
        selenium.setPageLoadStrategy("none");
        assertEquals("none", selenium.getPageLoadStrategy());
    }

    @Test
    void testDynamicHintsSettersAndGetters() {
        CrawlProperties.DynamicHints dynamicHints = new CrawlProperties.DynamicHints();
        
        dynamicHints.setScriptHeavyThreshold(15);
        assertEquals(15, dynamicHints.getScriptHeavyThreshold());
        
        dynamicHints.setForceSeleniumPatterns(List.of("/app", "/dashboard"));
        assertEquals(2, dynamicHints.getForceSeleniumPatterns().size());
        assertTrue(dynamicHints.getForceSeleniumPatterns().contains("/app"));
        assertTrue(dynamicHints.getForceSeleniumPatterns().contains("/dashboard"));
    }

    @Test
    void testNestedClassesInitialization() {
        CrawlProperties properties = new CrawlProperties();
        
        CrawlProperties.Selenium selenium = new CrawlProperties.Selenium();
        properties.setSelenium(selenium);
        assertEquals(selenium, properties.getSelenium());
        
        CrawlProperties.DynamicHints dynamicHints = new CrawlProperties.DynamicHints();
        properties.setDynamicHints(dynamicHints);
        assertEquals(dynamicHints, properties.getDynamicHints());
    }
}
