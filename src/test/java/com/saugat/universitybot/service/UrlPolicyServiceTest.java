package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UrlPolicyServiceTest {

    private UrlPolicyService service;
    private CrawlProperties props;

    @BeforeEach
    void setUp() {
        props = mock(CrawlProperties.class);
        service = new UrlPolicyService(props);
    }

    @Test
    void testIsAllowedWithValidUrl() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertTrue(service.isAllowed("https://example.com/page"));
    }

    @Test
    void testIsAllowedWithSubdomain() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertTrue(service.isAllowed("https://sub.example.com/page"));
    }

    @Test
    void testIsAllowedWithEmptyDomains() {
        when(props.getAllowedDomains()).thenReturn(List.of());
        
        assertTrue(service.isAllowed("https://anydomain.com/page"));
    }

    @Test
    void testIsAllowedWithDisallowedDomain() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://otherdomain.com/page"));
    }

    @Test
    void testIsAllowedWithImageExtension() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://example.com/image.jpg"));
        assertFalse(service.isAllowed("https://example.com/image.png"));
        assertFalse(service.isAllowed("https://example.com/image.gif"));
    }

    @Test
    void testIsAllowedWithPdfExtension() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://example.com/document.pdf"));
    }

    @Test
    void testIsAllowedWithVideoExtension() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://example.com/video.mp4"));
    }

    @Test
    void testIsAllowedWithCssExtension() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://example.com/style.css"));
    }

    @Test
    void testIsAllowedWithJsExtension() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("https://example.com/script.js"));
    }

    @Test
    void testIsAllowedWithInvalidUrl() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("not-a-valid-url"));
    }

    @Test
    void testIsAllowedWithNullHost() {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed("file:///path/to/file"));
    }

    @Test
    void testNormalizeWithHttps() {
        String normalized = service.normalize("https://example.com/page");
        
        assertEquals("https://example.com/page", normalized);
    }

    @Test
    void testNormalizeWithHttp() {
        String normalized = service.normalize("HTTP://EXAMPLE.COM/PAGE");
        
        assertEquals("http://example.com/PAGE", normalized);
    }

    @Test
    void testNormalizeWithoutScheme() {
        String normalized = service.normalize("example.com/page");
        
        assertEquals("https://example.com/page", normalized);
    }

    @Test
    void testNormalizeWithBlankPath() {
        String normalized = service.normalize("https://example.com");
        
        assertEquals("https://example.com/", normalized);
    }

    @Test
    void testNormalizeWithQuery() {
        String normalized = service.normalize("https://example.com/page?param=value");
        
        assertEquals("https://example.com/page?param=value", normalized);
    }

    @Test
    void testNormalizeWithStandardPort() {
        String normalized = service.normalize("https://example.com:443/page");
        
        assertEquals("https://example.com/page", normalized);
    }

    @Test
    void testNormalizeWithNonStandardPort() {
        String normalized = service.normalize("https://example.com:8443/page");
        
        assertEquals("https://example.com:8443/page", normalized);
    }

    @Test
    void testNormalizeWithHttpPort80() {
        String normalized = service.normalize("http://example.com:80/page");
        
        assertEquals("http://example.com/page", normalized);
    }
}
