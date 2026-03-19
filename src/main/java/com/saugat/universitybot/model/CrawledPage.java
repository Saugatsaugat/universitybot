package com.saugat.universitybot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;


@Entity
@Table(name = "crawledPage")
public class CrawledPage extends EntityChangeTracker {
    @Column(name = "url", length = 1000)
    private String url;

    @Column(name = "title", length = 500)
    private String title;

    @Lob
    @Column(name = "cleaned_text", columnDefinition = "TEXT")
    private String cleanedText;

    public CrawledPage() {
    }

    public CrawledPage(String url, String title, String cleanedText) {
        this.url = url;
        this.title = title;
        this.cleanedText = cleanedText;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCleanedText() {
        return cleanedText;
    }

    public void setCleanedText(String cleanedText) {
        this.cleanedText = cleanedText;
    }
}
