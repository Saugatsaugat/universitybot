package com.saugat.universitybot.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class TextCleaner {

    private static final Pattern CONTROL_CHARS        = Pattern.compile("[\\p{Cc}&&[^\\r\\n\\t]]+");
    private static final Pattern NBSP_CHARS           = Pattern.compile("[\\u00A0\\u2007\\u202F]");
    private static final Pattern EXCESS_BLANK_LINES   = Pattern.compile("(?:\\h*\\R\\h*){3,}");
    private static final Pattern EXCESS_HORIZONTAL_WS = Pattern.compile("[\\t\\x0B\\f\\r ]+");

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+|www\\.\\S+");

    private static final Pattern EMOJI_PATTERN = Pattern.compile(
            "[\\x{1F000}-\\x{1FFFF}" +
                    "\\x{2600}-\\x{27BF}" +
                    "\\x{FE00}-\\x{FE0F}" +
                    "\\x{200D}" +
                    "\\x{20D0}-\\x{20FF}]+",
            Pattern.UNICODE_CHARACTER_CLASS
    );

    private static final Pattern BOILERPLATE = Pattern.compile(
            "(?im)\\b(?:" +
                    "privacy\\s+policy|cookie\\s+policy|terms\\s+of\\s+(?:use|service)|" +
                    "all\\s+rights\\s+reserved|copyright\\s+©?|©\\s*\\d{4}|" +
                    "skip\\s+to\\s+(?:main\\s+)?content|" +
                    "click\\s+here|read\\s+more|learn\\s+more|" +
                    "follow\\s+us|connect\\s+with\\s+us|" +
                    "accept\\s+cookies?|we\\s+use\\s+cookies?" +
                    ")\\b.*"
    );

    private static final Pattern TRAILING_SEPARATORS =
            Pattern.compile("[ \\t]*[|\\-—/\\\\]+[ \\t]*$", Pattern.MULTILINE);


    private static final Pattern STAT_BADGE_LINE = Pattern.compile(
            "^[\\d,.]+ (?:Faculty|Students?|Programs?|Courses?|Staff|Alumni|Researchers?)\\s*$",
            Pattern.MULTILINE | Pattern.CASE_INSENSITIVE
    );


    private static final Pattern NAV_ONLY_LINE = Pattern.compile(
            "(?im)^(?:(?:Home|About|Admissions?|Departments?|Research|Faculty|Contact|" +
                    "Programs?|News|Events?|Alumni|Login|Search|Menu|Apply Now)\\s*[|\\-•·]?\\s*){2,}$"
    );

    private TextCleaner() {}

    public static String clean(String text) {
        if (text == null || text.isBlank()) return "";

        String s = Normalizer.normalize(text, Normalizer.Form.NFKC);

        s = NBSP_CHARS.matcher(s).replaceAll(" ");
        s = s.replace("\r\n", "\n").replace('\r', '\n');
        s = CONTROL_CHARS.matcher(s).replaceAll(" ");

        s = EMOJI_PATTERN.matcher(s).replaceAll(" ");

        s = URL_PATTERN.matcher(s).replaceAll(" ");
        s = BOILERPLATE.matcher(s).replaceAll(" ");
        s = TRAILING_SEPARATORS.matcher(s).replaceAll("");

        s = STAT_BADGE_LINE.matcher(s).replaceAll("");
        s = NAV_ONLY_LINE.matcher(s).replaceAll("");

        s = EXCESS_HORIZONTAL_WS.matcher(s).replaceAll(" ");
        s = s.replaceAll(" *\n *", "\n");

        s = deduplicateLines(s);
        s = EXCESS_BLANK_LINES.matcher(s).replaceAll("\n\n");

        s = dropJunkLines(s);

        return s.trim();
    }

    private static String deduplicateLines(String text) {
        String[] lines   = text.split("\n", -1);
        List<String> out = new ArrayList<>(lines.length);
        String prev      = null;

        for (String line : lines) {
            String normalized = line.strip();
            if (normalized.isEmpty() || !normalized.equalsIgnoreCase(prev)) {
                out.add(line);
                if (!normalized.isEmpty()) prev = normalized;
            }
        }
        return String.join("\n", out);
    }


    private static String dropJunkLines(String text) {
        String[] lines   = text.split("\n", -1);
        List<String> out = new ArrayList<>(lines.length);

        for (String line : lines) {
            String stripped = line.strip();
            if (stripped.isEmpty()) {
                out.add(line);
                continue;
            }
            if (stripped.startsWith("##") || stripped.startsWith("Page:")) {
                out.add(line);
                continue;
            }
            long letterCount = stripped.chars().filter(Character::isLetter).count();
            if (letterCount < 4) continue;

            out.add(line);
        }
        return String.join("\n", out);
    }
}