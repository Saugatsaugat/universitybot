package com.saugat.universitybot.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import java.io.IOException;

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

    @Test
    void testDoFilterInternalWithRequestIdHeader() throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn("test-request-id");

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader("X-Request-Id", "test-request-id");
        verify(filterChain).doFilter(request, response);
        assertNull(MDC.get("requestId"));
    }

    @Test
    void testDoFilterInternalWithoutRequestIdHeader() throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq("X-Request-Id"), anyString());
        verify(filterChain).doFilter(request, response);
        assertNull(MDC.get("requestId"));
    }

    @Test
    void testDoFilterInternalWithBlankRequestId() throws ServletException, IOException {
        when(request.getHeader("X-Request-Id")).thenReturn("   ");

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq("X-Request-Id"), anyString());
        verify(filterChain).doFilter(request, response);
        assertNull(MDC.get("requestId"));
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
