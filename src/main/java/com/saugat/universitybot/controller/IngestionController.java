package com.saugat.universitybot.controller;

import com.saugat.universitybot.service.IngestionService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingest")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/{pageId}")
    public String ingestPage(@PathVariable Long pageId) {
        int count = ingestionService.ingestPage(pageId);
        return "Stored %d chunk(s) for page %d".formatted(count, pageId);
    }

    @PostMapping("/all")
    public String ingestAll() {
        int count = ingestionService.ingestAll();
        return "Stored %d chunk(s) across all pages".formatted(count);
    }
}
