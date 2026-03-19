package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.repository.CrawledPageRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {
    private final CrawledPageRepository pageRepository;
    private final ChunkingService chunkingService;
    private final VectorStore vectorStore;

    public IngestionService(CrawledPageRepository pageRepository,
                            ChunkingService chunkingService,
                            VectorStore vectorStore) {
        this.pageRepository = pageRepository;
        this.chunkingService = chunkingService;
        this.vectorStore = vectorStore;
    }

    public int ingestPage(Long pageId) {
        CrawledPage page = pageRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Page not found"));

        List<String> chunks = chunkingService.chunkText(page.getCleanedText(), 1200, 200);

        List<Document> docs = chunks.stream()
                .map(chunk -> {
                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("title", page.getTitle());
                    metadata.put("url", page.getUrl());
                    return new Document(chunk, metadata);
                })
                .toList();

        vectorStore.add(docs);
        return docs.size();
    }

}
