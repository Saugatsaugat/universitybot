package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.repository.CrawledPageRepository;
import com.saugat.universitybot.util.TextCleaner;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CrawlService {

    private static final String USER_AGENT = "Mozilla/5.0 (compatible; UniversityBot/1.0)";
    private static final int TIMEOUT_MILLIS = 15_000;
    private static final int MAX_PAGES = 20;
    private static final int MAX_DEPTH = 2;

    private static final Pattern MUSTACHE_EXPR = Pattern.compile("\\{\\{[^{}]+}}");

    private static final Pattern UNICODE_ESCAPE = Pattern.compile("\\\\u([0-9a-fA-F]{4})");

    private static final Pattern JS_ARRAY_PROPERTY =
            Pattern.compile("(\\w+)\\s*:\\s*(\\[\\s*\\{)", Pattern.DOTALL);

    private static final List<String> UI_NOISE_PHRASES = List.of(
            "no departments found",
            "try adjusting your search",
            "try adjusting",
            "view details",
            "apply now",
            "download brochure",
            "explore departments",
            "scrollintoview",
            "badge-stem", "badge-hum", "badge-soc", "badge-bus", "badge-arts", "badge-health",
            "document.body.style",
            "overflow: hidden",
            "activecategory",
            "filteredDepartments",
            "matchcat",
            "matchsearch",
            "#app",
            "createapp",
            "mount(",
            "fadein", "fadeup",
            "behavior: smooth"
    );

    private final CrawledPageRepository repository;

    public CrawlService(CrawledPageRepository repository) {
        this.repository = repository;
    }

    public CrawledPage crawlSinglePage(String url) throws IOException {
        URI startUri = resolveStartUri(url);
        LinkedHashSet<String> aggregatedParts = new LinkedHashSet<>();
        Set<String> visited = new LinkedHashSet<>();
        ArrayDeque<CrawlTarget> queue = new ArrayDeque<>();
        queue.add(new CrawlTarget(startUri, 0));

        String title = "";

        while (!queue.isEmpty() && visited.size() < MAX_PAGES) {
            CrawlTarget target = queue.removeFirst();
            URI pageUri = normalizeUri(target.uri());

            if (!visited.add(pageUri.toString())) continue;

            Document document = loadDocument(pageUri);
            if (title.isBlank()) title = document.title();

            aggregatedParts.add("Source URL: " + pageUri);
            appendDocumentContent(aggregatedParts, document, pageUri);

            if (target.depth() >= MAX_DEPTH) continue;

            for (URI linkUri : extractCandidateLinks(document, pageUri)) {
                if (!sameSite(startUri, linkUri) || !looksLikeHtmlPage(linkUri)) continue;
                String normalizedLink = normalizeUri(linkUri).toString();
                if (!visited.contains(normalizedLink)) {
                    queue.addLast(new CrawlTarget(linkUri, target.depth() + 1));
                }
            }
        }

        String cleaned = TextCleaner.clean(String.join("\n\n", aggregatedParts));

        CrawledPage page = new CrawledPage();
        page.setUrl(startUri.toString());
        page.setTitle(title);
        page.setCleanedText(cleaned);

        return repository.save(page);
    }

    private void appendDocumentContent(Set<String> parts, Document document, URI pageUri) throws IOException {

        addIfMeaningful(parts, document.title());

        for (Element meta : document.select("meta[name=description], meta[property^=og:], meta[name^=twitter:]")) {
            addIfMeaningful(parts, meta.attr("content"));
        }

        for (Element heading : document.select("h1, h2, h3, h4, h5, h6")) {
            String text = heading.text();
            if (!isMustachePlaceholder(text)) {
                addIfMeaningful(parts, text);
            }
        }

        for (Element el : document.select("main, article, section, p, li, td, th, blockquote")) {
            String text = el.text();
            if (!isMustachePlaceholder(text) && !isUiNoise(text)) {
                addIfMeaningful(parts, text);
            }
        }

        for (Element anchor : document.select("a[href]")) {
            String text = cleanSnippet(anchor.text());
            String titleAttr = cleanSnippet(anchor.attr("title"));
            if (!isUiNoise(text))      addIfMeaningful(parts, text);
            if (!isUiNoise(titleAttr)) addIfMeaningful(parts, titleAttr);
        }

        for (Element button : document.select("button")) {
            String text = button.text();
            if (!isUiNoise(text)) addIfMeaningful(parts, text);
        }

        for (Element media : document.select("img[alt], img[title]")) {
            addIfMeaningful(parts, media.attr("alt"));
            addIfMeaningful(parts, media.attr("title"));
        }

        for (Element structuredData : document.select("script[type=application/ld+json]")) {
            extractReadableStrings(structuredData.data(), false)
                    .forEach(v -> addIfMeaningful(parts, v));
        }

        for (Element script : document.select("script")) {
            if (!isJavaScript(script)) continue;

            String src = script.attr("src");
            String scriptBody;

            if (!src.isBlank()) {
                URI scriptUri = pageUri.resolve(src);
                if (!isLocalResource(pageUri, scriptUri)) continue;
                scriptBody = readText(scriptUri);
            } else {
                scriptBody = script.data();
                if (scriptBody == null || scriptBody.isBlank()) continue;
            }

            extractStructuredJsData(scriptBody).forEach(v -> addIfMeaningful(parts, v));

            if (!looksLikeVueAppScript(scriptBody)) {
                extractReadableStrings(scriptBody, true)
                        .forEach(v -> addIfMeaningful(parts, v));
            }
        }
    }

    private List<String> extractStructuredJsData(String code) {
        List<String> results = new ArrayList<>();

        Set<String> emittedArrayNames = new HashSet<>();

        Matcher arrayMatcher = JS_ARRAY_PROPERTY.matcher(code);
        while (arrayMatcher.find()) {
            String propertyName = arrayMatcher.group(1);
            int arrayStart = arrayMatcher.start(2);

            if (isNonSemanticArrayName(propertyName)) continue;

            String slice = extractBalancedBlock(code, arrayStart, '[', ']');
            if (slice == null) continue;

            List<String> objects = splitTopLevelObjects(slice);
            for (String obj : objects) {
                String summary = summarizeJsObject(propertyName, obj);
                if (summary != null && !summary.isBlank()) {
                    results.add(summary);
                }
            }

            emittedArrayNames.add(propertyName);
        }

        return results;
    }


    private String summarizeJsObject(String arrayName, String objLiteral) {

        Pattern kvPattern = Pattern.compile(
                "(\\w+)\\s*:\\s*" +
                        "(?:" +
                        "'((?:[^'\\\\]|\\\\.)*)'" +
                        "|" +
                        "\"((?:[^\"\\\\]|\\\\.)*)\"" +
                        "|" +
                        "([\\d]+)" +
                        ")",
                Pattern.DOTALL
        );

        Matcher kv = kvPattern.matcher(objLiteral);
        List<String> pairs = new ArrayList<>();

        while (kv.find()) {
            String key   = kv.group(1);
            String value = kv.group(2) != null ? kv.group(2)
                    : kv.group(3) != null ? kv.group(3)
                      : kv.group(4);

            if (value == null || value.isBlank()) continue;
            value = normalizeScriptLiteral(value).trim();
            if (value.length() < 2) continue;

            if (isNonSemanticKey(key)) continue;
            if (isUiNoise(value)) continue;

            pairs.add(key + ": " + value);
        }

        if (pairs.isEmpty()) return null;
        return "[" + arrayName + "] " + String.join(" / ", pairs);
    }

    private static final Pattern SINGLE_QUOTED_STRING =
            Pattern.compile("'((?:[^'\\\\]|\\\\.){3,})'", Pattern.DOTALL);
    private static final Pattern DOUBLE_QUOTED_STRING =
            Pattern.compile("\"((?:[^\"\\\\]|\\\\.){3,})\"", Pattern.DOTALL);
    private static final Pattern TEMPLATE_STRING =
            Pattern.compile("`((?:[^`\\\\]|\\\\.){3,})`", Pattern.DOTALL);

    private List<String> extractReadableStrings(String code, boolean isScript) {
        List<String> results = new ArrayList<>();
        extractReadableStrings(code, SINGLE_QUOTED_STRING, results, isScript);
        extractReadableStrings(code, DOUBLE_QUOTED_STRING, results, isScript);
        extractReadableStrings(code, TEMPLATE_STRING,      results, isScript);
        return results;
    }

    private void extractReadableStrings(String code, Pattern pattern,
                                        List<String> results, boolean isScript) {
        Matcher matcher = pattern.matcher(code);
        while (matcher.find()) {
            String candidate = normalizeScriptLiteral(matcher.group(1));
            if (isMeaningfulScriptString(candidate, isScript)) {
                results.add(candidate);
            }
        }
    }

    private String extractBalancedBlock(String code, int startIndex, char open, char close) {
        int depth = 0;
        int end = startIndex;
        for (int i = startIndex; i < code.length(); i++) {
            char c = code.charAt(i);
            if      (c == open)  depth++;
            else if (c == close) {
                depth--;
                if (depth == 0) { end = i; break; }
            }
        }
        if (end <= startIndex) return null;
        return code.substring(startIndex + 1, end);
    }

    private List<String> splitTopLevelObjects(String arrayContent) {
        List<String> objects = new ArrayList<>();
        int depth = 0;
        int start = -1;

        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    objects.add(arrayContent.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objects;
    }

    private String normalizeScriptLiteral(String value) {
        String unescaped = value
                .replace("\\n", " ")
                .replace("\\r", " ")
                .replace("\\t", " ")
                .replace("\\\"", "\"")
                .replace("\\'", "'")
                .replace("\\`", "`")
                .replace("\\\\", "\\");

        Matcher unicodeMatcher = UNICODE_ESCAPE.matcher(unescaped);
        StringBuffer buffer = new StringBuffer();
        while (unicodeMatcher.find()) {
            String decoded = String.valueOf((char) Integer.parseInt(unicodeMatcher.group(1), 16));
            unicodeMatcher.appendReplacement(buffer, Matcher.quoteReplacement(decoded));
        }
        unicodeMatcher.appendTail(buffer);
        return buffer.toString();
    }

    private boolean isMustachePlaceholder(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        return trimmed.startsWith("{{") && trimmed.endsWith("}}");
    }

    private boolean isUiNoise(String value) {
        if (value == null || value.isBlank()) return false;
        String lower = value.toLowerCase(Locale.ROOT);
        return UI_NOISE_PHRASES.stream().anyMatch(lower::contains);
    }

    private boolean looksLikeVueAppScript(String script) {
        return script.contains("createApp") ||
                script.contains("Vue.createApp") ||
                script.contains("data()") ||
                script.contains("departments:") ||
                script.contains("v-for") ||
                script.contains("v-if");
    }


    private boolean isNonSemanticKey(String key) {
        return Set.of(
                "color", "icon", "id", "src", "href", "class", "style",
                "type", "key", "ref", "slot", "is"
        ).contains(key.toLowerCase(Locale.ROOT));
    }

    private boolean isNonSemanticArrayName(String name) {
        return Set.of(
                "categories", "colors", "styles", "icons",
                "badges", "tabs", "links", "navlinks"
        ).contains(name.toLowerCase(Locale.ROOT));
    }

    private boolean isMeaningfulScriptString(String value, boolean isScript) {
        String normalized = cleanSnippet(value);
        if (normalized.length() < 3 || normalized.length() > 1000) return false;
        if (!normalized.chars().anyMatch(Character::isLetter))      return false;

        String lower = normalized.toLowerCase(Locale.ROOT);

        if (lower.startsWith("http://") || lower.startsWith("https://")) return false;
        if (lower.startsWith("./") || lower.startsWith("../"))            return false;
        if (lower.contains("document.") || lower.contains("window."))     return false;
        if (lower.contains("function("))                                   return false;
        if (isUiNoise(lower))                                              return false;

        if (isScript) {
            if (normalized.matches("^\\(.*\\)\\s*=>.*") ||
                    normalized.matches("^\\w+\\s*=>.*")) {
                return false;
            }
        }

        return true;
    }

    private List<URI> extractCandidateLinks(Document document, URI pageUri) {
        List<URI> links = new ArrayList<>();
        for (Element anchor : document.select("a[href]")) {
            String href = anchor.attr("href").trim();
            if (href.isBlank() || href.startsWith("#")
                    || href.startsWith("javascript:")
                    || href.startsWith("mailto:")) {
                continue;
            }
            links.add(pageUri.resolve(href));
        }
        return links;
    }

    private Document loadDocument(URI uri) throws IOException {
        String scheme = uri.getScheme();
        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
            return Jsoup.connect(uri.toString())
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MILLIS)
                    .followRedirects(true)
                    .get();
        }
        if ("file".equalsIgnoreCase(scheme)) {
            Path path = Path.of(uri);
            return Jsoup.parse(path.toFile(), "UTF-8", uri.toString());
        }
        throw new IOException("Unsupported URL scheme: " + uri);
    }

    private String readText(URI uri) throws IOException {
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            return Files.readString(Path.of(uri));
        }
        Connection.Response response = Jsoup.connect(uri.toString())
                .userAgent(USER_AGENT)
                .timeout(TIMEOUT_MILLIS)
                .ignoreContentType(true)
                .execute();
        return response.body();
    }

    private URI resolveStartUri(String rawUrl) throws IOException {
        try {
            URI parsed = new URI(rawUrl.trim());
            if (parsed.getScheme() != null) return parsed;
        } catch (URISyntaxException ignored) {}

        Path path = Path.of(rawUrl).toAbsolutePath().normalize();
        if (!Files.exists(path)) throw new IOException("Invalid crawl target: " + rawUrl);
        return path.toUri();
    }

    private URI normalizeUri(URI uri) {
        try {
            return new URI(uri.getScheme(), uri.getAuthority(), uri.getPath(), uri.getQuery(), null);
        } catch (URISyntaxException ex) {
            return uri;
        }
    }

    private boolean sameSite(URI startUri, URI candidateUri) {
        if ("file".equalsIgnoreCase(startUri.getScheme())) {
            return "file".equalsIgnoreCase(candidateUri.getScheme());
        }
        return startUri.getHost() != null
                && startUri.getHost().equalsIgnoreCase(candidateUri.getHost())
                && effectivePort(startUri) == effectivePort(candidateUri);
    }

    private boolean looksLikeHtmlPage(URI uri) {
        String path = uri.getPath();
        if (path == null || path.isBlank()) return true;
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith("/")
                || lower.endsWith(".html")
                || lower.endsWith(".htm")
                || !lower.matches(".*\\.[a-z0-9]{1,6}$");
    }

    private boolean isLocalResource(URI pageUri, URI resourceUri) {
        if ("file".equalsIgnoreCase(resourceUri.getScheme())) return true;
        return sameSite(pageUri, resourceUri);
    }

    private boolean isJavaScript(Element script) {
        String type = script.attr("type").trim().toLowerCase(Locale.ROOT);
        return type.isBlank()
                || "text/javascript".equals(type)
                || "application/javascript".equals(type)
                || "module".equals(type);
    }

    private void addIfMeaningful(Set<String> parts, String rawText) {
        String cleaned = cleanSnippet(rawText);
        if (!cleaned.isBlank() && !isUiNoise(cleaned)) {
            parts.add(cleaned);
        }
    }

    private String cleanSnippet(String rawText) {
        if (rawText == null || rawText.isBlank()) return "";

        String normalized = Normalizer.normalize(rawText, Normalizer.Form.NFKC);

        normalized = MUSTACHE_EXPR.matcher(normalized).replaceAll(" ");

        normalized = normalized.replace('\u00A0', ' ');
        normalized = normalized.replaceAll("\\s+", " ").trim();
        return normalized;
    }

    private int effectivePort(URI uri) {
        if (uri.getPort() != -1) return uri.getPort();
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }

    private record CrawlTarget(URI uri, int depth) {}
}