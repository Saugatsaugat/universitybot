package com.saugat.universitybot.wrapper;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String question) {
}
