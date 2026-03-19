package com.saugat.universitybot.service;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.repository.CrawledPageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrawlServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void crawlsLocalSpaIncludingInlineScriptStringsAndLinkedPages() throws IOException {
        Path appJs = tempDir.resolve("app.js");
        Path aboutHtml = tempDir.resolve("about.html");
        Path indexHtml = tempDir.resolve("index.html");

        Files.writeString(appJs, """
                const labels = ['Admissions Office', 'Undergraduate Programs', 'Scholarship Support'];
                """);

        Files.writeString(aboutHtml, """
                <!DOCTYPE html>
                <html lang="en">
                <head><title>About LLM University</title></head>
                <body>
                    <main>
                        <h2>Admissions and Aid</h2>
                        <p>Our advisors guide students from application to enrollment.</p>
                    </main>
                </body>
                </html>
                """);

        Files.writeString(indexHtml, """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <title>Departments - LLM University</title>
                    <meta name="description" content="Explore every academic department." />
                    <script src="app.js"></script>
                </head>
                <body>
                    <div id="app">
                        <h1>{{ pageTitle }}</h1>
                        <p>Browse our academic programs.</p>
                        <a href="about.html">About</a>
                    </div>
                    <script>
                        const departments = [
                            { name: 'Computer Science & Engineering', shortDesc: 'AI, systems, and software engineering.' },
                            { name: 'Biomedical Sciences', shortDesc: 'Genomics, imaging, and therapeutics.' }
                        ];
                    </script>
                </body>
                </html>
                """);

        CrawledPageRepository repository = mock(CrawledPageRepository.class);
        when(repository.save(any(CrawledPage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CrawlService service = new CrawlService(repository);
        CrawledPage page = service.crawlSinglePage(indexHtml.toString());

        assertEquals("Departments - LLM University", page.getTitle());
        assertTrue(page.getCleanedText().contains("Explore every academic department."));
        assertTrue(page.getCleanedText().contains("Computer Science & Engineering"));
        assertTrue(page.getCleanedText().contains("Biomedical Sciences"));
        assertTrue(page.getCleanedText().contains("Admissions Office"));
        assertTrue(page.getCleanedText().contains("Admissions and Aid"));
        assertTrue(page.getCleanedText().contains("Our advisors guide students from application to enrollment."));
    }
}
