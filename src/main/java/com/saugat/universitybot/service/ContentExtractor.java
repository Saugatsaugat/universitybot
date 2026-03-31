package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.model.PageType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Service
public class ContentExtractor {

    private static final String NOISE_SELECTOR =
            "nav, header, footer, aside, " +
                    "[class*='nav'], [class*='menu'], [class*='sidebar'], [class*='breadcrumb'], " +
                    "[class*='cookie'], [class*='banner'], [class*='popup'], [class*='modal'], " +
                    "[class*='toast'], [class*='alert'], [class*='social'], [class*='share'], " +
                    "[class*='related'], [class*='recommend'], [class*='widget'], " +
                    "[id*='nav'], [id*='menu'], [id*='sidebar'], [id*='footer'], [id*='header'], " +
                    "script, style, noscript, iframe, svg, button, form, " +
                    ".sr-only, [aria-hidden='true']";

    private static final String CONTENT_SELECTOR =
            "main, article, [role='main'], " +
                    "h1, h2, h3, h4, h5, h6, " +
                    "p, li, td, th, blockquote, figcaption, " +
                    "section > div, .content, .entry-content, .post-content, .page-content";

    private static final int MIN_ELEMENT_TEXT_LEN = 30;

    /**
     * Sentinel used to separate logical items (e.g. department records) stored
     * in a single {@code CrawlResult.text} field. {@link IngestionService} splits
     * on this to create one vector per item rather than one blob.
     */
    public static final String ITEM_SENTINEL = "---ITEM---";

    private final CrawlProperties props;
    private final VueDataExtractor vueDataExtractor;

    public ContentExtractor(CrawlProperties props, VueDataExtractor vueDataExtractor) {
        this.props = props;
        this.vueDataExtractor = vueDataExtractor;
    }

    public boolean looksDynamic(String url, Document doc) {
        boolean forced = props.getDynamicHints().getForceSeleniumPatterns()
                .stream().anyMatch(url::contains);
        if (forced) return true;

        int scriptCount   = doc.select("script").size();
        boolean emptyBody = doc.body() == null || doc.body().text().trim().length() < 40;
        boolean spaRoot   = !doc.select("#app, #root, [ng-app], [data-reactroot]").isEmpty();

        return spaRoot || (scriptCount >= props.getDynamicHints().getScriptHeavyThreshold() && emptyBody);
    }

    public CrawlResult fromDocument(String url, Document doc, PageType type) {
        List<String> links = doc.select("a[href]").stream()
                .map(a -> a.absUrl("href"))
                .filter(h -> !h.isBlank())
                .distinct()
                .toList();

        String title = doc.title();
        String text;

        if (vueDataExtractor.canHandle(doc)) {
            List<String> items = vueDataExtractor.extractDepartments(doc);
            text = items.isEmpty()
                    ? extractCleanText(doc)
                    : String.join("\n" + ITEM_SENTINEL + "\n", items);
        } else {
            text = extractCleanText(doc);
        }

        return new CrawlResult(url, title, doc.outerHtml(), text, links, type, true, null);
    }

    public CrawlResult fromRenderedHtml(String url, String html) {
        Document doc = Jsoup.parse(html, url);
        return fromDocument(url, doc, PageType.DYNAMIC);
    }

    public CrawlResult failure(String url, String error) {
        return new CrawlResult(url, null, null, null, null, null, false, error);
    }

    private String extractCleanText(Document doc) {
        Document clone = doc.clone();
        clone.select(NOISE_SELECTOR).remove();

        Element root = clone.selectFirst("main, article, [role='main']");
        if (root == null) root = clone.body();
        if (root == null) return "";

        StringJoiner joiner = new StringJoiner("\n\n");

        String pageTitle = doc.title();
        if (pageTitle != null && !pageTitle.isBlank()) {
            joiner.add("Page: " + pageTitle.trim());
        }

        String currentHeading = null;
        List<String> currentBlock = new ArrayList<>();

        for (Element el : root.select(CONTENT_SELECTOR)) {
            String tag  = el.tagName().toLowerCase();
            String text = el.ownText().isBlank() ? el.text() : el.ownText();
            text = text.trim();

            if (text.isBlank()) continue;

            if (isHeading(tag)) {
                if (!currentBlock.isEmpty()) {
                    joiner.add(buildBlock(currentHeading, currentBlock));
                    currentBlock.clear();
                }
                currentHeading = text;
            } else {
                if (isNoiseText(text)) continue;
                if (text.length() < MIN_ELEMENT_TEXT_LEN && !tag.equals("td") && !tag.equals("th")) continue;
                currentBlock.add(text);
            }
        }

        if (!currentBlock.isEmpty()) {
            joiner.add(buildBlock(currentHeading, currentBlock));
        }

        return joiner.toString();
    }

    private boolean isHeading(String tag) {
        return tag.equals("h1") || tag.equals("h2") || tag.equals("h3")
                || tag.equals("h4") || tag.equals("h5") || tag.equals("h6");
    }

    private String buildBlock(String heading, List<String> lines) {
        StringBuilder sb = new StringBuilder();
        if (heading != null && !heading.isBlank()) {
            sb.append("## ").append(heading).append("\n");
        }
        sb.append(String.join("\n", lines));
        return sb.toString();
    }

    private boolean isNoiseText(String text) {
        long letterCount = text.chars().filter(Character::isLetter).count();
        long emojiCount  = text.codePoints().filter(cp -> cp >= 0x1F300).count();
        if (emojiCount > 2 && letterCount < 20) return true;

        String lower = text.toLowerCase();
        if (text.length() < 60 && isNavLike(lower)) return true;

        return false;
    }

    private static final List<String> NAV_TOKENS = List.of(
            "home", "admissions", "contact", "faculty", "research",
            "about us", "login", "sign in", "sign up", "register",
            "search", "menu", "close", "back to top", "skip to"
    );

    private boolean isNavLike(String lower) {
        String remaining = lower;
        for (String token : NAV_TOKENS) remaining = remaining.replace(token, "");
        return remaining.replaceAll("[^a-z]", "").length() < 4;
    }
}