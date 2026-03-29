package com.saugat.universitybot.service;

import com.saugat.universitybot.config.CrawlProperties;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Set;

@Service
public class UrlPolicyService {

    private static final Set<String> SKIP_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".svg", ".webp",
            ".pdf", ".zip", ".rar", ".gz", ".tar",
            ".mp4", ".mp3", ".avi", ".mov",
            ".woff", ".woff2", ".ttf", ".eot",
            ".ico", ".css", ".js", ".map"
    );

    private final CrawlProperties props;

    public UrlPolicyService(CrawlProperties props) {
        this.props = props;
    }

    public boolean isAllowed(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (host == null) return false;

            // If no domains are configured, allow any host; otherwise check suffix match
            boolean domainAllowed = props.getAllowedDomains().isEmpty()
                    || props.getAllowedDomains().stream().anyMatch(host::endsWith);
            if (!domainAllowed) return false;

            String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase();
            return SKIP_EXTENSIONS.stream().noneMatch(path::endsWith);
        } catch (Exception e) {
            return false;
        }
    }


    public String normalize(String url) {
        URI uri = URI.create(url);
        String scheme = uri.getScheme()  == null ? "https" : uri.getScheme().toLowerCase();
        String host   = uri.getHost()    == null ? ""      : uri.getHost().toLowerCase();
        String path   = (uri.getPath()   == null || uri.getPath().isBlank()) ? "/" : uri.getPath();
        String query  = uri.getQuery();
        int    port   = uri.getPort();

        StringBuilder normalized = new StringBuilder(scheme).append("://").append(host);
        if (port != -1 && port != 80 && port != 443) {
            normalized.append(':').append(port);
        }
        normalized.append(path);
        if (query != null && !query.isBlank()) {
            normalized.append('?').append(query);
        }
        return normalized.toString();
    }
}