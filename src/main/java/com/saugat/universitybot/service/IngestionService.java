package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.repository.CrawledPageRepository;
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

    private final CrawledPageRepository pageRepository;
    private final ChunkingService       chunkingService;
    private final VectorStore           vectorStore;

    public IngestionService(CrawledPageRepository pageRepository,
                            ChunkingService chunkingService,
                            VectorStore vectorStore) {
        this.pageRepository = pageRepository;
        this.chunkingService = chunkingService;
        this.vectorStore     = vectorStore;
    }

    /**
     * Ingests a single page by ID.
     * Deletes any previously ingested chunks for this page first to prevent duplicates.
     *
     * @return number of chunks ingested, or 0 if page text was empty
     * @throws IllegalArgumentException if pageId does not exist
     * @throws IllegalStateException    if page text is blank (crawl likely failed)
     */
    public int ingestPage(Long pageId) {
        CrawledPage page = pageRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Page not found: " + pageId));

        String text = page.getCleanedText();
        if (text == null || text.isBlank()) {
            throw new IllegalStateException(
                    "Page " + pageId + " has no cleaned text — was it crawled successfully?"
            );
        }

        deleteByPageId(pageId);

        List<String> chunks = chunkingService.chunkText(text, CHUNK_SIZE, CHUNK_OVERLAP);

        if (chunks.isEmpty()) {
            log.warn("Page {} ('{}') produced no chunks after cleaning", pageId, page.getTitle());
            return 0;
        }

        int total = chunks.size();
        List<Document> docs = new java.util.ArrayList<>(total);

        for (int i = 0; i < total; i++) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("pageId",      pageId);
            metadata.put("title",       page.getTitle());
            metadata.put("url",         page.getUrl());
            metadata.put("chunkIndex",  i);
            metadata.put("totalChunks", total);
            docs.add(new Document(chunks.get(i), metadata));
        }

        vectorStore.add(docs);
        log.info("Ingested {} chunks for page {} ('{}')", total, pageId, page.getTitle());
        return total;
    }

    /**
     * Fix 5: Re-ingests every page in the repository.
     * Useful after a full re-crawl.
     *
     * @return total number of chunks ingested across all pages
     */
    public int ingestAll() {
        List<CrawledPage> pages = pageRepository.findAll();
        int total = 0;

        for (CrawledPage page : pages) {
            try {
                total += ingestPage(page.getId());
            } catch (IllegalStateException e) {
                log.warn("Skipping page {}: {}", page.getId(), e.getMessage());
            }
        }

        log.info("ingestAll complete: {} chunks across {} pages", total, pages.size());
        return total;
    }

    /**
     * Removes all vectors previously ingested for a given pageId.
     * Spring AI VectorStore filter expression syntax used here.
     */
    private void deleteByPageId(Long pageId) {
        vectorStore.delete(List.of(pageId.toString()));
    }
}