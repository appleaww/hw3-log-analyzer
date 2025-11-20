package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class StatsReportTest {

    @Test
    void jsonTest() throws IOException {
        Path testLog = Paths.get("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {"--path", testLog.toString(), "--format", "json", "--output", "output.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        String json = Files.readString(Paths.get("output.json"));
        assertTrue(json.contains("\"totalRequestsCount\" : 1") || json.contains("\"totalRequestsCount\":1"));

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Paths.get("output.json"));
    }

    @Test
    void markdownTest() throws IOException {
        Path testLog = Paths.get("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {"--path", testLog.toString(), "--format", "markdown", "--output", "output.md"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        String md = Files.readString(Paths.get("output.md"));
        assertTrue(md.contains("Total Requests | 1"));

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Paths.get("output.md"));
    }

    @Test
    void adocTest() throws IOException {
        Path testLog = Paths.get("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {"--path", testLog.toString(), "--format", "adoc", "--output", "output.ad"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        String adoc = Files.readString(Paths.get("output.ad"));
        assertTrue(adoc.contains("Total Requests | 1"));

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Paths.get("output.ad"));
    }
}
