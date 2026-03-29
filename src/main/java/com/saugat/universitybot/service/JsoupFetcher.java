package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class JsoupFetcher {

    private final CrawlProperties props;

    public JsoupFetcher(CrawlProperties props) {
        this.props = props;
    }

    public Document fetch(String url) throws IOException {
        return Jsoup.connect(url)
                .userAgent(props.getUserAgent())
                .timeout(props.getRequestTimeoutMs())
                .followRedirects(true)
                .ignoreHttpErrors(true)
                .get();
    }
}