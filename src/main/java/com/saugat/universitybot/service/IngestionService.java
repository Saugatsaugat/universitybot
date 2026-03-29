package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.repository.CrawlResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private static final int CHUNK_SIZE    = 600;
    private static final int CHUNK_OVERLAP = 100;

//    private final CrawledPageRepository pageRepository;
    private final CrawlResultRepository crawlResultRepository;
    private final ChunkingService       chunkingService;
    private final VectorStore           vectorStore;

    public IngestionService(CrawlResultRepository pageRepository,
                            ChunkingService chunkingService,
                            VectorStore vectorStore) {
        this.crawlResultRepository = pageRepository;
//        this.pageRepository = pageRepository;
        this.chunkingService = chunkingService;
        this.vectorStore     = vectorStore;
    }

    public int ingestPage(Long pageId) {
        CrawlResult page = crawlResultRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Page not found: " + pageId));

        String text = page.getText();
        if (text == null || text.isBlank()) {
            throw new IllegalStateException(
                    "Page " + pageId + " has no cleaned text — was it crawled successfully?"
            );
        }

//        deleteByPageId(pageId);

        List<String> chunks = chunkingService.chunkText(text, CHUNK_SIZE, CHUNK_OVERLAP);

        if (chunks.isEmpty()) {
            log.warn("Page {} ('{}') produced no chunks after cleaning", pageId, page.getTitle());
            return 0;
        }

        int total = chunks.size();
        List<Document> docs = new java.util.ArrayList<>(total);

        for (int i = 0; i < total; i++) {
            docs.add(new Document(chunks.get(i), Map.of(
                    "pageId",      pageId,
                    "title",       page.getTitle() != null ? page.getTitle() : "",
                    "url",         page.getUrl(),
                    "chunkIndex",  i,
                    "totalChunks", total
            )));
        }

        vectorStore.add(docs);
        log.info("Ingested {} chunks for page {} ('{}')", total, pageId, page.getTitle());
        return total;
    }

    public int ingestAll() {
        List<CrawlResult> pages = crawlResultRepository.findAll();
        int total = 0;

        for (CrawlResult page : pages) {
            try {
                total += ingestPage(page.getId());
            } catch (IllegalStateException e) {
                log.warn("Skipping page {}: {}", page.getId(), e.getMessage());
            }
        }

        log.info("ingestAll complete: {} chunks across {} pages", total, pages.size());
        return total;
    }


    private void deleteByPageId(Long pageId) {
        vectorStore.delete(List.of(pageId.toString()));
    }
}