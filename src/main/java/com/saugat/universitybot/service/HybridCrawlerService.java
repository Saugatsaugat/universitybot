package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.model.PageType;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class HybridCrawlerService {

    private static final Logger log = LoggerFactory.getLogger(HybridCrawlerService.class);

    private final JsoupFetcher jsoupFetcher;
    private final SeleniumFetcher seleniumFetcher;
    private final ContentExtractor extractor;

    public HybridCrawlerService(JsoupFetcher jsoupFetcher,
                                SeleniumFetcher seleniumFetcher,
                                ContentExtractor extractor) {
        this.jsoupFetcher = jsoupFetcher;
        this.seleniumFetcher = seleniumFetcher;
        this.extractor = extractor;
    }

    public CrawlResult crawlSingle(String url) {
        try {
            Document doc = jsoupFetcher.fetch(url);

            if (extractor.looksDynamic(url, doc)) {
                log.debug("Page looks dynamic, switching to Selenium: {}", url);
                return fetchWithSelenium(url);
            }

            return extractor.fromDocument(url, doc, PageType.STATIC);

        } catch (Exception jsoupEx) {
            log.warn("Jsoup failed for [{}]: {}. Retrying with Selenium.", url, jsoupEx.getMessage());
            return fetchWithSelenium(url);
        }
    }

    private CrawlResult fetchWithSelenium(String url) {
        try {
            String html = seleniumFetcher.fetchRenderedHtml(url);
            return extractor.fromRenderedHtml(url, html);
        } catch (Exception seleniumEx) {
            log.error("Selenium also failed for [{}]: {}", url, seleniumEx.getMessage());
            return extractor.failure(url, "Selenium failed: " + seleniumEx.getMessage());
        }
    }
}