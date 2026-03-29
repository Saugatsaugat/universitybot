package com.saugat.universitybot.config;

//import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import tools.jackson.databind.DeserializationFeature;

import java.time.Duration;

@Configuration
public class SeleniumConfig {

    private final CrawlProperties props;

    public SeleniumConfig(CrawlProperties props) {
        this.props = props;
    }

    @Bean
    @Scope("prototype")
    public WebDriver webDriver() {
        /*
        This was causing issue. Removed dependency
         */
//        WebDriverManager.chromedriver().setup();


        ChromeOptions options = new ChromeOptions();
        if (props.isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=%d,%d".formatted(
                props.getSelenium().getWindowWidth(),
                props.getSelenium().getWindowHeight()));
        options.addArguments("--user-agent=" + props.getUserAgent());
        options.setPageLoadStrategy(
                PageLoadStrategy.valueOf(props.getSelenium().getPageLoadStrategy().toUpperCase()));

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(props.getSelenium().getPageLoadTimeoutSec()))
                .scriptTimeout(Duration.ofSeconds(props.getSelenium().getScriptTimeoutSec()));
        return driver;
    }

}