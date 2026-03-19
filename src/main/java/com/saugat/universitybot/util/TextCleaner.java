package com.saugat.universitybot.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class TextCleaner {

    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\p{Cc}&&[^\\r\\n\\t]]+");
    private static final Pattern NBSP_CHARS = Pattern.compile("[\\u00A0\\u2007\\u202F]");
    private static final Pattern SKIP_LINKS = Pattern.compile("(?im)\\bskip\\s+to\\s+(?:main\\s+)?content\\b");
    private static final Pattern POLICY_BOILERPLATE = Pattern.compile("(?im)\\b(?:privacy|cookie)\\s+policy\\b");
    private static final Pattern EXCESS_BLANK_LINES = Pattern.compile("(?:\\h*\\R\\h*){3,}");
    private static final Pattern EXCESS_HORIZONTAL_WHITESPACE = Pattern.compile("[\\t\\x0B\\f\\r ]+");

    private TextCleaner() {
    }

    public static String clean(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String cleaned = Normalizer.normalize(text, Normalizer.Form.NFKC);
        cleaned = NBSP_CHARS.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replace("\r\n", "\n").replace('\r', '\n');
        cleaned = CONTROL_CHARS.matcher(cleaned).replaceAll(" ");
        cleaned = SKIP_LINKS.matcher(cleaned).replaceAll(" ");
        cleaned = POLICY_BOILERPLATE.matcher(cleaned).replaceAll(" ");
        cleaned = EXCESS_HORIZONTAL_WHITESPACE.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replaceAll(" *\n *", "\n");
        cleaned = EXCESS_BLANK_LINES.matcher(cleaned).replaceAll("\n\n");

        return cleaned.trim();
    }
}
