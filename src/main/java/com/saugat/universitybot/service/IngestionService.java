package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.repository.CrawlResultRepository;
import com.saugat.universitybot.util.TextCleaner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private static final int CHUNK_SIZE             = 800;
    private static final int CHUNK_OVERLAP          = 150;
    private static final int MIN_CLEANED_TEXT_CHARS = 100;

    private final CrawlResultRepository crawlResultRepository;
    private final ChunkingService       chunkingService;
    private final VectorStore           vectorStore;

    public IngestionService(CrawlResultRepository crawlResultRepository,
                            ChunkingService chunkingService,
                            VectorStore vectorStore) {
        this.crawlResultRepository = crawlResultRepository;
        this.chunkingService       = chunkingService;
        this.vectorStore           = vectorStore;
    }

    public int ingestPage(Long pageId) {
        CrawlResult page = crawlResultRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Page not found: " + pageId));

        String rawText = page.getText();
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalStateException(
                    "Page " + pageId + " has no extracted text — was it crawled successfully?");
        }

        List<Document> docs;

        if (rawText.contains(ContentExtractor.ITEM_SENTINEL)) {
            docs = ingestAsItems(page, rawText);
        } else {
            docs = ingestAsChunks(page, rawText);
        }

        if (docs.isEmpty()) {
            log.warn("Page {} ('{}') produced no embeddable documents", pageId, page.getTitle());
            return 0;
        }

        vectorStore.add(docs);
        log.info("Ingested {} documents for page {} ('{}')", docs.size(), pageId, page.getTitle());
        return docs.size();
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

        log.info("ingestAll complete: {} documents across {} pages", total, pages.size());
        return total;
    }

    private List<Document> ingestAsItems(CrawlResult page, String rawText) {
        String[] items = rawText.split(ContentExtractor.ITEM_SENTINEL);
        List<Document> docs = new ArrayList<>();

        for (int i = 0; i < items.length; i++) {
            String item = TextCleaner.clean(items[i]);
            if (item.length() < MIN_CLEANED_TEXT_CHARS) {
                log.debug("Skipping short item {} on page {}", i, page.getId());
                continue;
            }

            String itemTitle = extractFirstFieldValue(item, "Department");
            if (itemTitle == null) itemTitle = page.getTitle();

            docs.add(new Document(item, Map.of(
                    "pageId",     page.getId(),
                    "title",      itemTitle,
                    "url",        page.getUrl(),
                    "itemIndex",  i,
                    "itemCount",  items.length
            )));
        }

        log.info("Split page {} into {} item documents", page.getId(), docs.size());
        return docs;
    }

    private List<Document> ingestAsChunks(CrawlResult page, String rawText) {
        String cleanedText = TextCleaner.clean(rawText);

        if (cleanedText.length() < MIN_CLEANED_TEXT_CHARS) {
            log.warn("Page {} ('{}') produced only {} chars after cleaning — skipping",
                    page.getId(), page.getTitle(), cleanedText.length());
            return List.of();
        }

        List<String> chunks = chunkingService.chunkText(cleanedText, CHUNK_SIZE, CHUNK_OVERLAP);
        List<Document> docs = new ArrayList<>(chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            docs.add(new Document(chunks.get(i), Map.of(
                    "pageId",      page.getId(),
                    "title",       page.getTitle() != null ? page.getTitle() : "",
                    "url",         page.getUrl(),
                    "chunkIndex",  i,
                    "totalChunks", chunks.size()
            )));
        }

        return docs;
    }

    private String extractFirstFieldValue(String text, String fieldName) {
        for (String line : text.split("\n")) {
            if (line.startsWith(fieldName + ": ")) {
                return line.substring(fieldName.length() + 2).trim();
            }
        }
        return null;
    }
}