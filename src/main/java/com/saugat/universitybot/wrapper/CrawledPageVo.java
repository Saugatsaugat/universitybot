package com.saugat.universitybot.wrapper;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CrawledPageVo extends EntityChangeTrackerVo {

    private String url;

    private String title;

    @JsonProperty("cleaned_text")
    private String cleanedText;

    public CrawledPageVo() {
    }

    public CrawledPageVo(String url, String title, String cleanedText) {
        this.url = url;
        this.title = title;
        this.cleanedText = cleanedText;
    }

    public CrawledPageVo(Long id, String url, String title, String cleanedText) {
        this.setId(id);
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
