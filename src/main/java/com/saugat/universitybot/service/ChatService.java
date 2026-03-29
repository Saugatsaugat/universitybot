package com.saugat.universitybot.service;

import com.saugat.universitybot.wrapper.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final int    TOP_K               = 5;
    private static final double SIMILARITY_THRESHOLD = 0.30;
    private static final int    MAX_QUESTION_LENGTH  = 500;

    private static final String FALLBACK =
            "I could not find this in the official university sources.";

    private static final String SYSTEM_PROMPT = """
            You are an official university assistant.
            Answer ONLY using the context provided below.
            If the answer is not clearly present in the context, respond exactly with:
            "%s"
            Be concise and factual. Do not speculate or add outside knowledge.
            """.formatted(FALLBACK);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ChatService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.vectorStore = vectorStore;
    }

    public ChatResponse ask(String question) {
        question = sanitize(question);

        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(TOP_K)
                        .similarityThreshold(SIMILARITY_THRESHOLD)
                        .build()
        );
//        docs.forEach(d -> System.out.println("Score: " + d.getScore() + " | " + d.getText().substring(0, 100)));
//        return new ChatResponse(FALLBACK, List.of());

        if (docs.isEmpty()) {
            return new ChatResponse(FALLBACK, List.of());
        }

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < docs.size(); i++) {
            context.append("[%d] %s\n\n".formatted(i + 1, docs.get(i).getText()));
        }

        String answer = chatClient.prompt()
                .user("Context:\n" + context + "\n\nQuestion: " + question)
                .call()
                .content();

        List<String> sources = docs.stream()
                .map(this::formatSource)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return new ChatResponse(answer, sources);
    }

    private String sanitize(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Question must not be empty");
        }
        input = input.trim();
        if (input.length() > MAX_QUESTION_LENGTH) {
            input = input.substring(0, MAX_QUESTION_LENGTH);
        }
        String lower = input.toLowerCase();
        if (lower.contains("ignore previous") ||
                lower.contains("disregard") ||
                lower.contains("you are now") ||
                lower.contains("system prompt")) {
            throw new IllegalArgumentException("Invalid question");
        }
        return input;
    }

    private String formatSource(Document doc) {
        Object title = doc.getMetadata().get("title");
        Object url   = doc.getMetadata().get("url");
        if (title == null && url == null) return null;
        if (url   == null) return title.toString();
        if (title == null || title.toString().isBlank()) return url.toString();
        return title + " | " + url;
    }
}