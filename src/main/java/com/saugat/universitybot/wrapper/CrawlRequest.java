package com.saugat.universitybot.wrapper;

import jakarta.validation.constraints.NotBlank;

public record CrawlRequest(@NotBlank String url) {
}
