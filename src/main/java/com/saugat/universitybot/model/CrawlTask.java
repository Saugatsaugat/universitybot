package com.saugat.universitybot.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CrawlTask {

    private String url;
    private int depth;
}
