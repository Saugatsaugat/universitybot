package com.saugat.universitybot.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class TextCleaner {

    private static final Pattern CONTROL_CHARS              = Pattern.compile("[\\p{Cc}&&[^\\r\\n\\t]]+");
    private static final Pattern NBSP_CHARS                 = Pattern.compile("[\\u00A0\\u2007\\u202F]");
    private static final Pattern SKIP_LINKS                 = Pattern.compile("(?im)\\bskip\\s+to\\s+(?:main\\s+)?content\\b");
    private static final Pattern EXCESS_BLANK_LINES         = Pattern.compile("(?:\\h*\\R\\h*){3,}");
    private static final Pattern EXCESS_HORIZONTAL_WS       = Pattern.compile("[\\t\\x0B\\f\\r ]+");

    private static final Pattern URL_PATTERN                =
            Pattern.compile("https?://\\S+|www\\.\\S+");

    private static final Pattern BOILERPLATE                = Pattern.compile(
            "(?im)\\b(?:" +
                    "privacy\\s+policy|cookie\\s+policy|terms\\s+of\\s+(?:use|service)|" +
                    "all\\s+rights\\s+reserved|copyright\\s+©?|©\\s*\\d{4}|" +
                    "skip\\s+to\\s+(?:main\\s+)?content|" +
                    "click\\s+here|read\\s+more|learn\\s+more|" +
                    "follow\\s+us|connect\\s+with\\s+us|" +
                    "accept\\s+cookies?|we\\s+use\\s+cookies?" +
                    ")\\b.*"
    );

    private static final Pattern TRAILING_SEPARATORS        =
            Pattern.compile("[ \\t]*[|\\-—/\\\\]+[ \\t]*$", Pattern.MULTILINE);

    private TextCleaner() {}

    public static String clean(String text) {
        if (text == null || text.isBlank()) return "";

        String cleaned = Normalizer.normalize(text, Normalizer.Form.NFKC);
        cleaned = NBSP_CHARS.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replace("\r\n", "\n").replace('\r', '\n');
        cleaned = CONTROL_CHARS.matcher(cleaned).replaceAll(" ");

        cleaned = URL_PATTERN.matcher(cleaned).replaceAll(" ");

        cleaned = BOILERPLATE.matcher(cleaned).replaceAll(" ");

        cleaned = EXCESS_HORIZONTAL_WS.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replaceAll(" *\n *", "\n");

        cleaned = TRAILING_SEPARATORS.matcher(cleaned).replaceAll("");

        cleaned = deduplicateLines(cleaned);

        cleaned = EXCESS_BLANK_LINES.matcher(cleaned).replaceAll("\n\n");

        return cleaned.trim();
    }

    private static String deduplicateLines(String text) {
        String[] lines = text.split("\n", -1);
        List<String> result = new ArrayList<>(lines.length);
        String prev = null;

        for (String line : lines) {
            String normalized = line.strip();
            // Keep blank lines as-is for structure; only deduplicate content lines
            if (normalized.isEmpty() || !normalized.equalsIgnoreCase(prev)) {
                result.add(line);
                if (!normalized.isEmpty()) prev = normalized;
            }
        }

        return String.join("\n", result);
    }
}