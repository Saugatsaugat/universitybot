package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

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

    @ParameterizedTest
    @MethodSource("provideSkippedExtensions")
    void testIsAllowedWithSkippedExtensions(String url) {
        when(props.getAllowedDomains()).thenReturn(List.of("example.com"));
        
        assertFalse(service.isAllowed(url));
    }

    private static Stream<Arguments> provideSkippedExtensions() {
        return Stream.of(
                Arguments.of("https://example.com/image.jpg"),
                Arguments.of("https://example.com/image.jpeg"),
                Arguments.of("https://example.com/image.png"),
                Arguments.of("https://example.com/image.gif"),
                Arguments.of("https://example.com/image.svg"),
                Arguments.of("https://example.com/image.webp"),
                Arguments.of("https://example.com/document.pdf"),
                Arguments.of("https://example.com/archive.zip"),
                Arguments.of("https://example.com/archive.rar"),
                Arguments.of("https://example.com/archive.gz"),
                Arguments.of("https://example.com/archive.tar"),
                Arguments.of("https://example.com/video.mp4"),
                Arguments.of("https://example.com/video.mp3"),
                Arguments.of("https://example.com/video.avi"),
                Arguments.of("https://example.com/video.mov"),
                Arguments.of("https://example.com/font.woff"),
                Arguments.of("https://example.com/font.woff2"),
                Arguments.of("https://example.com/font.ttf"),
                Arguments.of("https://example.com/font.eot"),
                Arguments.of("https://example.com/favicon.ico"),
                Arguments.of("https://example.com/style.css"),
                Arguments.of("https://example.com/script.js"),
                Arguments.of("https://example.com/source.map")
        );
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
