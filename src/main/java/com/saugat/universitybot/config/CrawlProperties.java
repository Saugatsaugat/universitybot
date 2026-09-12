package com.saugat.universitybot.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

@Data
@Validated
@ConfigurationProperties(prefix = "crawler")
@Component
public class CrawlProperties {

    @NotBlank
    private String baseUrl;

    private List<String> allowedDomains = Collections.emptyList();

    @Min(1)
    private int maxDepth = 3;

    @Min(1)
    private int maxPages = 200;

    @Min(1000)
    private int requestTimeoutMs = 15000;

    @Min(0)
    private int politenessDelayMs = 1000;

    @Min(0)
    private int retries = 2;

    private boolean headless = true;
    private String userAgent = "Mozilla/5.0 universitybot/1.0";

    private Selenium selenium = new Selenium();
    private DynamicHints dynamicHints = new DynamicHints();

    @Data
    public static class Selenium {
        private boolean enabled = true;
        private String browser = "chrome";
        private int pageLoadTimeoutSec = 30;
        private int scriptTimeoutSec = 20;
        private int explicitWaitSec = 15;
        private int windowWidth = 1440;
        private int windowHeight = 2200;
        private String pageLoadStrategy = "eager";
    }

    @Data
    public static class DynamicHints {
        private int scriptHeavyThreshold = 5;
        private List<String> forceSeleniumPatterns = Collections.emptyList();
    }
}