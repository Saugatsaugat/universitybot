package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SeleniumFetcher {

    private final ObjectProvider<WebDriver> webDriverProvider;
    private final CrawlProperties props;

    public SeleniumFetcher(ObjectProvider<WebDriver> webDriverProvider, CrawlProperties props) {
        this.webDriverProvider = webDriverProvider;
        this.props = props;
    }

    public String fetchRenderedHtml(String url) {
        WebDriver driver = webDriverProvider.getObject();
        try {
            driver.get(url);

            WebDriverWait wait = new WebDriverWait(
                    driver, Duration.ofSeconds(props.getSelenium().getExplicitWaitSec()));

            wait.until(d -> {
                Object state = ((JavascriptExecutor) d).executeScript("return document.readyState");
                return "complete".equals(state) || "interactive".equals(state);
            });

            wait.until(d -> {
                Long len = (Long) ((JavascriptExecutor) d)
                        .executeScript("return document.body ? document.body.innerText.length : 0;");
                return len != null && len > 50;
            });

            return driver.getPageSource();
        } finally {
            driver.quit();
        }
    }
}