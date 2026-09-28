package com.saugat.universitybot.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestIdFilterTest {

    private RequestIdFilter filter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new RequestIdFilter();
        MDC.clear();
    }

    @ParameterizedTest
    @MethodSource("provideHeaderScenarios")
    void testDoFilterInternalWithVariousHeaders(String headerValue, boolean shouldExpectGeneratedValue) throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn(headerValue);

        filter.doFilterInternal(request, response, filterChain);

        if (shouldExpectGeneratedValue) {
            verify(response).setHeader(eq("X-Request-Id"), anyString());
        } else {
            verify(response).setHeader("X-Request-Id", headerValue);
        }
        verify(filterChain).doFilter(request, response);
        assertNull(MDC.get("requestId"));
    }

    private static Stream<Arguments> provideHeaderScenarios() {
        return Stream.of(
                Arguments.of("test-request-id", false),
                Arguments.of(null, true),
                Arguments.of("   ", true),
                Arguments.of("", true)
        );
    }

    @Test
    void testDoFilterInternalGeneratesUniqueId() throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq("X-Request-Id"), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternalClearsMdcOnException() throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn("test-id");
        doThrow(new RuntimeException("Test exception")).when(filterChain).doFilter(request, response);

        assertThrows(RuntimeException.class, () -> {
            filter.doFilterInternal(request, response, filterChain);
        });

        assertNull(MDC.get("requestId"));
    }
}
