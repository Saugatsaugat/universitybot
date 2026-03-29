package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.repository.CrawlResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PersistenceService {

    private static final Logger log = LoggerFactory.getLogger(PersistenceService.class);

    private final CrawlResultRepository crawlResultRepository;

    public PersistenceService(CrawlResultRepository crawlResultRepository) {
        this.crawlResultRepository = crawlResultRepository;
    }

    public void save(CrawlResult result) {
        try {
            crawlResultRepository.save(result);
        } catch (Exception e) {
            log.error("Failed to persist crawl result for URL [{}]: {}", result.getUrl(), e.getMessage());
            throw new RuntimeException("Failed to persist crawl result for: " + result.getUrl(), e);
        }
    }
}