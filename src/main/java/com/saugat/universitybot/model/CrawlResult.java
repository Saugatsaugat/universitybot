package com.saugat.universitybot.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "crawl_result")
public class CrawlResult extends EntityChangeTracker {

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    @Column(name = "title")
    private String title;

    @Lob
    @Column(name = "html", columnDefinition = "TEXT")
    private String html;

    @Lob
    @Column(name = "text", columnDefinition = "TEXT")
    private String text;

    @ElementCollection
    @CollectionTable(
            name = "crawl_result_links",
            joinColumns = @JoinColumn(name = "crawl_result_id")
    )
    @Column(name = "link", length = 2048)
    private List<String> discoveredLinks;

    @Enumerated(EnumType.STRING)
    @Column(name = "page_type", length = 20)
    private PageType pageType;

    @Column(name = "success", nullable = false)
    private boolean success;

    @Column(name = "error", length = 1024)
    private String error;
}