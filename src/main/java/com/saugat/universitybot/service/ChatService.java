package com.saugat.universitybot.service;

import com.saugat.universitybot.wrapper.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ChatService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    public ChatResponse ask(String question) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );

        String context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        String prompt = """
                You are a university assistant.
                Answer only from the provided official university context.
                If the answer is not in the context, say:
                "I could not find this in the official university sources."
                Keep the answer short and factual.
                At the end, mention the source title if possible.
                
                Question:
                %s
                
                Context:
                %s
                """.formatted(question, context);

        String answer = chatClient.prompt(prompt)
                .call()
                .content();

        List<String> sources = docs.stream()
                .map(d -> d.getMetadata().get("title") + " | " + d.getMetadata().get("url"))
                .distinct()
                .toList();

        return new ChatResponse(answer, sources);
    }
}