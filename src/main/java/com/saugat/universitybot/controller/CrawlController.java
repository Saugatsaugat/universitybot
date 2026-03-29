package com.saugat.universitybot.controller;

import com.saugat.universitybot.config.CrawlProperties;
import com.saugat.universitybot.service.CrawlOrchestrator;
import com.saugat.universitybot.wrapper.CrawlRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/crawler")
public class CrawlController {

    private final CrawlOrchestrator orchestrator;
    private final CrawlProperties props;

    public CrawlController(CrawlOrchestrator orchestrator, CrawlProperties props) {
        this.orchestrator = orchestrator;
        this.props = props;
    }

    @PostMapping("/start")
    public Map<String, Object> start(@Valid @RequestBody(required = false) CrawlRequest request) {
        String startUrl = (request != null && request.url() != null && !request.url().isBlank())
                ? request.url()
                : props.getBaseUrl();

        return orchestrator.crawl(startUrl);
    }
}