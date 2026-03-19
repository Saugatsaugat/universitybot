package com.saugat.universitybot.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {

    private static final int MIN_CHUNK_CHARS = 80;

    public List<String> chunkText(String text, int chunkSize, int overlap) {
        if (text == null || text.isBlank()) return List.of();

        if (overlap >= chunkSize) {
            throw new IllegalArgumentException(
                    "overlap (" + overlap + ") must be less than chunkSize (" + chunkSize + ")"
            );
        }

        List<String> chunks = new ArrayList<>();
        int start = 0;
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

            if (chunk.length() >= MIN_CHUNK_CHARS) {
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
}