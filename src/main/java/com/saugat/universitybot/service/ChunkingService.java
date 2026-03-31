package com.saugat.universitybot.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {

    private static final int MIN_CHUNK_CHARS = 120;

    public List<String> chunkText(String text, int chunkSize, int overlap) {
        if (text == null || text.isBlank()) return List.of();

        if (overlap >= chunkSize) {
            throw new IllegalArgumentException(
                    "overlap (%d) must be less than chunkSize (%d)".formatted(overlap, chunkSize));
        }

        List<Section> sections = splitIntoSections(text);
        List<String> chunks    = new ArrayList<>();

        for (Section section : sections) {
            String body = section.body().trim();
            if (body.isBlank()) continue;

            List<String> sectionChunks = slideWindow(body, chunkSize, overlap);

            for (String chunk : sectionChunks) {
                // Prepend heading so every chunk carries its own context
                String finalChunk = section.heading() != null
                        ? section.heading() + ": " + chunk
                        : chunk;

                if (finalChunk.length() >= MIN_CHUNK_CHARS) {
                    chunks.add(finalChunk);
                }
            }
        }

        return chunks;
    }

    private List<Section> splitIntoSections(String text) {
        List<Section> sections = new ArrayList<>();
        String[] lines         = text.split("\n", -1);

        String currentHeading  = null;
        StringBuilder currentBody = new StringBuilder();

        for (String line : lines) {
            String stripped = line.strip();

            if (stripped.startsWith("## ")) {
                // Flush previous section
                if (!currentBody.isEmpty()) {
                    sections.add(new Section(currentHeading, currentBody.toString().trim()));
                    currentBody.setLength(0);
                }
                currentHeading = stripped.substring(3).trim();

            } else if (stripped.startsWith("Page: ")) {
                // The top-level page title — treat body-less, just captures the title
                // as the "intro" heading for any text before the first ##
                if (!currentBody.isEmpty()) {
                    sections.add(new Section(currentHeading, currentBody.toString().trim()));
                    currentBody.setLength(0);
                }
                currentHeading = stripped.substring(6).trim();

            } else {
                currentBody.append(line).append("\n");
            }
        }

        // Flush last section
        if (!currentBody.isEmpty()) {
            sections.add(new Section(currentHeading, currentBody.toString().trim()));
        }

        return sections;
    }

    private List<String> slideWindow(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start  = 0;
        int length = text.length();

        while (start < length) {
            int end = Math.min(start + chunkSize, length);

            if (end < length) {
                int sentenceEnd = findSentenceBoundary(text, end, Math.min(end + 120, length));
                if (sentenceEnd != -1) {
                    end = sentenceEnd;
                } else {
                    int wordEnd = findWordBoundary(text, end);
                    if (wordEnd != -1) end = wordEnd;
                }
            }

            String chunk = text.substring(start, end).strip();
            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end >= length) break;

            int nextStart = end - overlap;
            int wordStart = findWordBoundaryReverse(text, nextStart);
            start = (wordStart != -1) ? wordStart : nextStart;
        }

        return chunks;
    }

    private int findSentenceBoundary(String text, int from, int to) {
        for (int i = from; i < to - 1; i++) {
            char c = text.charAt(i);
            if ((c == '.' || c == '!' || c == '?') && Character.isWhitespace(text.charAt(i + 1))) {
                return i + 1;
            }
        }
        return -1;
    }

    private int findWordBoundary(String text, int pos) {
        int limit = Math.min(pos + 50, text.length());
        for (int i = pos; i < limit; i++) {
            if (Character.isWhitespace(text.charAt(i))) return i;
        }
        return -1;
    }

    private int findWordBoundaryReverse(String text, int pos) {
        pos = Math.max(0, pos);
        for (int i = pos; i > Math.max(0, pos - 50); i--) {
            if (Character.isWhitespace(text.charAt(i))) return i + 1;
        }
        return -1;
    }

    private record Section(String heading, String body) {}
}