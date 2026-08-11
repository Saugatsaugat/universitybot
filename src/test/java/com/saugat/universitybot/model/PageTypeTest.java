package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageTypeTest {

    @Test
    void testEnumValues() {
        assertEquals(2, PageType.values().length);
        assertEquals(PageType.STATIC, PageType.valueOf("STATIC"));
        assertEquals(PageType.DYNAMIC, PageType.valueOf("DYNAMIC"));
    }

    @Test
    void testStaticValue() {
        PageType type = PageType.STATIC;
        assertEquals("STATIC", type.name());
    }

    @Test
    void testDynamicValue() {
        PageType type = PageType.DYNAMIC;
        assertEquals("DYNAMIC", type.name());
    }
}
