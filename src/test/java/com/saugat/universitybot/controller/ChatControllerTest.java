package com.saugat.universitybot.controller;

import com.saugat.universitybot.service.ChatService;
import com.saugat.universitybot.wrapper.ChatRequest;
import com.saugat.universitybot.wrapper.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatControllerTest {

    private ChatController controller;
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = mock(ChatService.class);
        controller = new ChatController(chatService);
    }

    @Test
    void testChatWithValidRequest() {
        ChatRequest request = new ChatRequest("What is the admission process?");
        ChatResponse expectedResponse = new ChatResponse(
                "The admission process involves...",
                List.of("https://university.edu/admissions")
        );

        when(chatService.ask("What is the admission process?")).thenReturn(expectedResponse);

        ChatResponse response = controller.chat(request);

        assertEquals(expectedResponse.answer(), response.answer());
        assertEquals(expectedResponse.sources(), response.sources());
    }

    @Test
    void testChatWithEmptyQuestion() {
        ChatRequest request = new ChatRequest("");
        ChatResponse expectedResponse = new ChatResponse(
                "Please provide a valid question",
                List.of()
        );

        when(chatService.ask("")).thenReturn(expectedResponse);

        ChatResponse response = controller.chat(request);

        assertEquals(expectedResponse.answer(), response.answer());
        assertTrue(response.sources().isEmpty());
    }

    @Test
    void testChatWithNoSources() {
        ChatRequest request = new ChatRequest("Test question");
        ChatResponse expectedResponse = new ChatResponse(
                "Test answer",
                List.of()
        );

        when(chatService.ask("Test question")).thenReturn(expectedResponse);

        ChatResponse response = controller.chat(request);

        assertEquals("Test answer", response.answer());
        assertTrue(response.sources().isEmpty());
    }

    @Test
    void testChatWithMultipleSources() {
        ChatRequest request = new ChatRequest("Scholarship information");
        ChatResponse expectedResponse = new ChatResponse(
                "We offer various scholarships...",
                List.of(
                        "https://university.edu/scholarships/merit",
                        "https://university.edu/scholarships/need",
                        "https://university.edu/financial-aid"
                )
        );

        when(chatService.ask("Scholarship information")).thenReturn(expectedResponse);

        ChatResponse response = controller.chat(request);

        assertEquals(3, response.sources().size());
        assertTrue(response.sources().contains("https://university.edu/scholarships/merit"));
    }
}
