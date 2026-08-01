package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CrawlResultTest {

    @Test
    void testDefaultConstructor() {
        CrawlResult result = new CrawlResult();
        assertNotNull(result);
        assertNull(result.getUrl());
        assertNull(result.getTitle());
        assertNull(result.getHtml());
        assertNull(result.getText());
        assertNull(result.getDiscoveredLinks());
        assertNull(result.getPageType());
        assertFalse(result.isSuccess());
        assertNull(result.getError());
    }

    @Test
    void testAllArgsConstructor() {
        List<String> links = List.of("https://example.com/page1", "https://example.com/page2");
        CrawlResult result = new CrawlResult();
        result.setUrl("https://example.com");
        result.setTitle("Test Page");
        result.setHtml("<html>...</html>");
        result.setText("Text content");
        result.setDiscoveredLinks(links);
        result.setPageType(PageType.STATIC);
        result.setSuccess(true);
        result.setError(null);

        assertEquals("https://example.com", result.getUrl());
        assertEquals("Test Page", result.getTitle());
        assertEquals("<html>...</html>", result.getHtml());
        assertEquals("Text content", result.getText());
        assertEquals(2, result.getDiscoveredLinks().size());
        assertEquals(PageType.STATIC, result.getPageType());
        assertTrue(result.isSuccess());
        assertNull(result.getError());
    }

    @Test
    void testSettersAndGetters() {
        CrawlResult result = new CrawlResult();
        
        result.setUrl("https://test.com");
        assertEquals("https://test.com", result.getUrl());
        
        result.setTitle("Test Title");
        assertEquals("Test Title", result.getTitle());
        
        result.setHtml("<html>test</html>");
        assertEquals("<html>test</html>", result.getHtml());
        
        result.setText("test text");
        assertEquals("test text", result.getText());
        
        result.setDiscoveredLinks(List.of("link1", "link2"));
        assertEquals(2, result.getDiscoveredLinks().size());
        
        result.setPageType(PageType.DYNAMIC);
        assertEquals(PageType.DYNAMIC, result.getPageType());
        
        result.setSuccess(false);
        assertFalse(result.isSuccess());
        
        result.setError("Connection timeout");
        assertEquals("Connection timeout", result.getError());
    }

    @Test
    void testInheritance() {
        CrawlResult result = new CrawlResult();
        assertTrue(result instanceof EntityChangeTracker);
        assertTrue(result instanceof PKEntity);
    }
}
