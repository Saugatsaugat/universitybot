package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import com.saugat.universitybot.model.CrawlResult;
import com.saugat.universitybot.model.CrawlTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CrawlOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(CrawlOrchestrator.class);

    private final CrawlProperties props;
    private final HybridCrawlerService hybridCrawlerService;
    private final UrlPolicyService urlPolicyService;
    private final PersistenceService persistenceService;

    public CrawlOrchestrator(CrawlProperties props,
                             HybridCrawlerService hybridCrawlerService,
                             UrlPolicyService urlPolicyService,
                             PersistenceService persistenceService) {
        this.props = props;
        this.hybridCrawlerService = hybridCrawlerService;
        this.urlPolicyService = urlPolicyService;
        this.persistenceService = persistenceService;
    }

    public Map<String, Object> crawl(String startUrl) {
        Queue<CrawlTask> queue   = new ArrayDeque<>();
        Set<String> visited      = ConcurrentHashMap.newKeySet();
        Map<String, Integer> failures = new HashMap<>();

        String normalizedStart = urlPolicyService.normalize(startUrl);
        queue.add(new CrawlTask(normalizedStart, 0));

        int crawled = 0;
        int success = 0;

        while (!queue.isEmpty() && crawled < props.getMaxPages()) {
            CrawlTask task = queue.poll();

            if (task.getDepth() > props.getMaxDepth())      continue;
            if (!urlPolicyService.isAllowed(task.getUrl())) continue;
            if (!visited.add(task.getUrl()))                continue;

            sleep(props.getPolitenessDelayMs());

            log.info("Crawling [{}/{}] depth={} url={}", crawled + 1, props.getMaxPages(),
                    task.getDepth(), task.getUrl());

            CrawlResult result = hybridCrawlerService.crawlSingle(task.getUrl());
            crawled++;

            if (result.isSuccess()) {
                success++;
                persistenceService.save(result);
                enqueueDiscoveredLinks(result, task.getDepth(), visited, queue);
            } else {
                int attempt = failures.getOrDefault(task.getUrl(), 0);
                if (attempt < props.getRetries()) {
                    log.warn("Retrying ({}/{}) url={}", attempt + 1, props.getRetries(), task.getUrl());
                    failures.put(task.getUrl(), attempt + 1);
                    queue.offer(task);
                } else {
                    log.error("Giving up on url={} after {} attempts", task.getUrl(), props.getRetries());
                }
            }
        }

        log.info("Crawl complete. visited={} crawled={} success={}", visited.size(), crawled, success);

        return Map.of(
                "startUrl",     startUrl,
                "visitedCount", visited.size(),
                "crawledCount", crawled,
                "successCount", success,
                "maxDepth",     props.getMaxDepth(),
                "maxPages",     props.getMaxPages()
        );
    }

    private void enqueueDiscoveredLinks(CrawlResult result, int currentDepth,
                                        Set<String> visited, Queue<CrawlTask> queue) {
        if (result.getDiscoveredLinks() == null) return;

        for (String link : result.getDiscoveredLinks()) {
            if (link == null || link.isBlank()) continue;
            if (!urlPolicyService.isAllowed(link))  continue;

            String normalized = safeNormalize(link);
            if (normalized != null && !visited.contains(normalized)) {
                queue.offer(new CrawlTask(normalized, currentDepth + 1));
            }
        }
    }

    private String safeNormalize(String url) {
        try {
            return urlPolicyService.normalize(url);
        } catch (Exception e) {
            log.debug("Could not normalize url [{}]: {}", url, e.getMessage());
            return null;
        }
    }

    private void sleep(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}