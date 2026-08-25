package com.saugat.universitybot.controller;

import com.saugat.universitybot.config.CrawlProperties;
import com.saugat.universitybot.service.CrawlOrchestrator;
import com.saugat.universitybot.wrapper.CrawlRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrawlControllerTest {

    private CrawlController controller;
    private CrawlOrchestrator orchestrator;
    private CrawlProperties props;

    @BeforeEach
    void setUp() {
        orchestrator = mock(CrawlOrchestrator.class);
        props = mock(CrawlProperties.class);
        controller = new CrawlController(orchestrator, props);
    }

    @Test
    void testStartWithValidRequest() {
        CrawlRequest request = new CrawlRequest("https://example.com");
        Map<String, Object> expectedResponse = Map.of("status", "success", "pages", 10);
        
        when(orchestrator.crawl("https://example.com")).thenReturn(expectedResponse);

        Map<String, Object> response = controller.start(request);

        assertEquals(expectedResponse, response);
    }

    @Test
    void testStartWithNullRequest() {
        when(props.getBaseUrl()).thenReturn("https://default.com");
        Map<String, Object> expectedResponse = Map.of("status", "success", "pages", 5);
        
        when(orchestrator.crawl("https://default.com")).thenReturn(expectedResponse);

        Map<String, Object> response = controller.start(null);

        assertEquals(expectedResponse, response);
    }

    @Test
    void testStartWithBlankUrl() {
        CrawlRequest request = new CrawlRequest("   ");
        when(props.getBaseUrl()).thenReturn("https://default.com");
        Map<String, Object> expectedResponse = Map.of("status", "success", "pages", 5);
        
        when(orchestrator.crawl("https://default.com")).thenReturn(expectedResponse);

        Map<String, Object> response = controller.start(request);

        assertEquals(expectedResponse, response);
    }

    @Test
    void testStartWithBaseUrlFallback() {
        CrawlRequest request = new CrawlRequest("");
        when(props.getBaseUrl()).thenReturn("https://fallback.com");
        Map<String, Object> expectedResponse = Map.of("status", "started");
        
        when(orchestrator.crawl("https://fallback.com")).thenReturn(expectedResponse);

        Map<String, Object> response = controller.start(request);

        assertEquals(expectedResponse, response);
    }
}
