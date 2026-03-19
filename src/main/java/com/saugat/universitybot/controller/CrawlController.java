package com.saugat.universitybot.controller;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.service.CrawlService;
import com.saugat.universitybot.wrapper.CrawlRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class CrawlController {

    private final CrawlService crawlService;

    public CrawlController(CrawlService crawlService) {
        this.crawlService = crawlService;
    }

    @PostMapping("/crawl")
    public CrawledPage crawl(@Valid @RequestBody CrawlRequest request) throws IOException{
        return crawlService.crawlSinglePage(request.url());
    }
}
