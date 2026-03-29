package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.model.PageType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentExtractor {

    private final CrawlProperties props;

    public ContentExtractor(CrawlProperties props) {
        this.props = props;
    }

    public boolean looksDynamic(String url, Document doc) {
        boolean forced = props.getDynamicHints().getForceSeleniumPatterns()
                .stream().anyMatch(url::contains);
        if (forced) return true;

        int scriptCount = doc.select("script").size();
        boolean almostEmptyBody = doc.body() == null
                || doc.body().text().trim().length() < 40;
        boolean spaRoot = !doc.select("#app, #root, [ng-app], [data-reactroot]").isEmpty();

        return spaRoot || (scriptCount >= props.getDynamicHints().getScriptHeavyThreshold() && almostEmptyBody);
    }

    public CrawlResult fromDocument(String url, Document doc, PageType type) {
        List<String> links = doc.select("a[href]").stream()
                .map(a -> a.absUrl("href"))
                .filter(h -> !h.isBlank())
                .distinct()
                .toList();

        String title = doc.title();
        String text  = doc.body() != null ? doc.body().text() : "";
        String html  = doc.outerHtml();

        return new CrawlResult(url, title, html, text, links, type, true, null);
    }

    public CrawlResult fromRenderedHtml(String url, String html) {
        Document doc = Jsoup.parse(html, url);
        return fromDocument(url, doc, PageType.DYNAMIC);
    }

    public CrawlResult failure(String url, String error) {
        return new CrawlResult(url, null, null, null, null, null, false, error);
    }
}