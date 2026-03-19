package com.saugat.universitybot.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextCleanerTest {

    @Test
    void returnsEmptyStringForNullOrBlankInput() {
        assertEquals("", TextCleaner.clean(null));
        assertEquals("", TextCleaner.clean("   \t\n  "));
    }

    @Test
    void removesBoilerplateAndNormalizesWhitespace() {
        String input = "  Skip to main content \u00A0 Program Overview\r\n\r\nPrivacy Policy\t2026\u0007 ";

        assertEquals("Program Overview\n\n2026", TextCleaner.clean(input));
    }

    @Test
    void preservesParagraphBreaksWhileCollapsingExtraWhitespace() {
        String input = "First\t\tparagraph\r\n\r\n\r\nSecond    paragraph";

        assertEquals("First paragraph\n\nSecond paragraph", TextCleaner.clean(input));
    }
}
