package com.saugat.universitybot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VueDataExtractor {

    private static final Logger log = LoggerFactory.getLogger(VueDataExtractor.class);

    private static final Pattern DEPARTMENTS_ARRAY = Pattern.compile(
            "departments\\s*:\\s*(\\[\\s*\\{)",
            Pattern.DOTALL
    );

    private static final Pattern SCALAR_FIELD = Pattern.compile(
            "(\\w+)\\s*:\\s*(?:'((?:[^'\\\\]|\\\\.)*)'|\"((?:[^\"\\\\]|\\\\.)*)\"|([\\d]+))",
            Pattern.DOTALL
    );

    private static final Pattern STRING_ARRAY_ITEM = Pattern.compile(
            "'((?:[^'\\\\]|\\\\.)*)'|\"((?:[^\"\\\\]|\\\\.)*)\""
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean canHandle(Document doc) {
        for (Element script : doc.select("script")) {
            String src = script.attr("src");
            if (!src.isBlank()) continue;
            String body = script.data();
            if (body.contains("createApp") && body.contains("departments")) {
                return true;
            }
        }
        return false;
    }

    public List<String> extractDepartments(Document doc) {
        List<String> results = new ArrayList<>();

        for (Element script : doc.select("script")) {
            if (!script.attr("src").isBlank()) continue;
            String body = script.data();
            if (!body.contains("createApp") || !body.contains("departments")) continue;

            Matcher arrayMatcher = DEPARTMENTS_ARRAY.matcher(body);
            if (!arrayMatcher.find()) continue;

            int arrayStart = arrayMatcher.start(1);
            String arraySlice = extractBalancedBlock(body, arrayStart, '[', ']');
            if (arraySlice == null) {
                log.warn("Could not extract balanced departments array from script");
                continue;
            }

            List<String> objectLiterals = splitTopLevelObjects(arraySlice);
            log.info("Found {} department objects in Vue data()", objectLiterals.size());

            for (String obj : objectLiterals) {
                String formatted = formatDepartment(obj);
                if (formatted != null && !formatted.isBlank()) {
                    results.add(formatted);
                }
            }

            break;
        }

        return results;
    }

    private String formatDepartment(String objLiteral) {
        String name        = extractScalar(objLiteral, "name");
        String category    = extractScalar(objLiteral, "category");
        String established = extractScalar(objLiteral, "established");
        String shortDesc   = extractScalar(objLiteral, "shortDesc");
        String desc        = extractScalar(objLiteral, "desc");
        String faculty     = extractScalar(objLiteral, "faculty");
        String students    = extractScalar(objLiteral, "students");
        String hod         = extractScalar(objLiteral, "hod");

        if (name == null || name.isBlank()) return null;

        List<String> programs   = extractStringArray(objLiteral, "programs");
        List<String> keyFaculty = extractKeyFaculty(objLiteral);

        StringBuilder sb = new StringBuilder();
        sb.append("Department: ").append(unescape(name)).append("\n");

        if (category    != null) sb.append("Category: ").append(unescape(category)).append("\n");
        if (established != null) sb.append("Established: ").append(established).append("\n");

        String description = (desc != null && !desc.isBlank()) ? desc : shortDesc;
        if (description  != null) sb.append("Description: ").append(unescape(description)).append("\n");

        if (!programs.isEmpty()) {
            sb.append("Programs: ").append(String.join(", ", programs.stream().map(this::unescape).toList())).append("\n");
        }
        if (faculty  != null) sb.append("Faculty Count: ").append(faculty).append("\n");
        if (students != null) sb.append("Student Count: ").append(students).append("\n");
        if (hod      != null) sb.append("Head of Department: ").append(unescape(hod)).append("\n");

        if (!keyFaculty.isEmpty()) {
            sb.append("Key Faculty: ").append(String.join(", ", keyFaculty)).append("\n");
        }

        return sb.toString().trim();
    }

    private String extractScalar(String obj, String fieldName) {
        Pattern p = Pattern.compile(
                "\\b" + Pattern.quote(fieldName) + "\\s*:\\s*" +
                        "(?:'((?:[^'\\\\]|\\\\.)*)'|\"((?:[^\"\\\\]|\\\\.)*)\"|([\\d]+))",
                Pattern.DOTALL
        );
        Matcher m = p.matcher(obj);
        if (!m.find()) return null;
        if (m.group(1) != null) return m.group(1);
        if (m.group(2) != null) return m.group(2);
        return m.group(3);
    }

    private List<String> extractStringArray(String obj, String fieldName) {
        Pattern p = Pattern.compile(
                "\\b" + Pattern.quote(fieldName) + "\\s*:\\s*(\\[)",
                Pattern.DOTALL
        );
        Matcher m = p.matcher(obj);
        if (!m.find()) return List.of();

        String slice = extractBalancedBlock(obj, m.start(1), '[', ']');
        if (slice == null) return List.of();

        List<String> items = new ArrayList<>();
        Matcher itemMatcher = STRING_ARRAY_ITEM.matcher(slice);
        while (itemMatcher.find()) {
            String val = itemMatcher.group(1) != null ? itemMatcher.group(1) : itemMatcher.group(2);
            if (val != null && !val.isBlank()) items.add(val);
        }
        return items;
    }

    private List<String> extractKeyFaculty(String obj) {
        Pattern p = Pattern.compile("\\bkeyFaculty\\s*:\\s*(\\[)", Pattern.DOTALL);
        Matcher m = p.matcher(obj);
        if (!m.find()) return List.of();

        String slice = extractBalancedBlock(obj, m.start(1), '[', ']');
        if (slice == null) return List.of();

        List<String> people = new ArrayList<>();
        for (String memberObj : splitTopLevelObjects(slice)) {
            String name = extractScalar(memberObj, "name");
            String role = extractScalar(memberObj, "role");
            if (name != null) {
                people.add(role != null ? unescape(name) + " (" + unescape(role) + ")" : unescape(name));
            }
        }
        return people;
    }

    private String extractBalancedBlock(String source, int startPos, char open, char close) {
        int depth = 0;
        for (int i = startPos; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == open)  depth++;
            if (c == close) depth--;
            if (depth == 0) return source.substring(startPos, i + 1);
        }
        return null;
    }

    private List<String> splitTopLevelObjects(String arrayContent) {
        List<String> objects = new ArrayList<>();
        int depth = 0, start = -1;

        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    objects.add(arrayContent.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objects;
    }

    private String unescape(String value) {
        if (value == null) return null;
        return value
                .replace("\\'", "'")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", " ")
                .replace("\\t", " ");
    }
}