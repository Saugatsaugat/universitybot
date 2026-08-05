package com.saugat.universitybot.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrawlTaskTest {

    @Test
    void testDefaultConstructor() {
        CrawlTask task = new CrawlTask("https://example.com", 3);
        assertEquals("https://example.com", task.getUrl());
        assertEquals(3, task.getDepth());
    }

    @Test
    void testSettersAndGetters() {
        CrawlTask task = new CrawlTask("https://example.com", 3);
        
        task.setUrl("https://newexample.com");
        assertEquals("https://newexample.com", task.getUrl());
        
        task.setDepth(5);
        assertEquals(5, task.getDepth());
    }

    @Test
    void testAllArgsConstructor() {
        CrawlTask task = new CrawlTask("https://test.com", 10);
        assertEquals("https://test.com", task.getUrl());
        assertEquals(10, task.getDepth());
    }
}
