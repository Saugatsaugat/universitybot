package com.saugat.universitybot.wrapper;

import java.util.List;

public record ChatResponse(String answer, List<String> sources) {
}
