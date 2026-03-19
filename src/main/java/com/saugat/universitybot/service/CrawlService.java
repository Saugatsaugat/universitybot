package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.repository.CrawledPageRepository;
import com.saugat.universitybot.util.TextCleaner;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class CrawlService {

    private final CrawledPageRepository repository;

    public CrawlService(CrawledPageRepository repository) {
        this.repository = repository;
    }

    public CrawledPage crawlSinglePage(String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(15000)
                .get();

        String title = doc.title();
        String text = doc.body() != null ? doc.body().text() : "";
        String cleaned = TextCleaner.clean(text);

        CrawledPage page = new CrawledPage();
        page.setUrl(url);
        page.setTitle(title);
        page.setCleanedText(cleaned);

        return repository.save(page);
    }
}
