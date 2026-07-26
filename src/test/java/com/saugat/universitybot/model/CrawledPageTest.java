package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrawledPageTest {

    @Test
    void testDefaultConstructor() {
        CrawledPage page = new CrawledPage();
        assertNotNull(page);
        assertNull(page.getUrl());
        assertNull(page.getTitle());
        assertNull(page.getCleanedText());
    }

    @Test
    void testParameterizedConstructor() {
        CrawledPage page = new CrawledPage("https://example.com", "Test Page", "Cleaned content");
        assertEquals("https://example.com", page.getUrl());
        assertEquals("Test Page", page.getTitle());
        assertEquals("Cleaned content", page.getCleanedText());
    }

    @Test
    void testSettersAndGetters() {
        CrawledPage page = new CrawledPage();
        
        page.setUrl("https://newexample.com");
        assertEquals("https://newexample.com", page.getUrl());
        
        page.setTitle("New Title");
        assertEquals("New Title", page.getTitle());
        
        page.setCleanedText("New cleaned text");
        assertEquals("New cleaned text", page.getCleanedText());
    }

    @Test
    void testInheritance() {
        CrawledPage page = new CrawledPage();
        assertTrue(page instanceof EntityChangeTracker);
        assertTrue(page instanceof PKEntity);
    }
}
