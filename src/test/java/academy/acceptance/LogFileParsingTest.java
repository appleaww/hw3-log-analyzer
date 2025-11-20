package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class LogFileParsingTest {

    @Test
    void localFileProcessingTest() throws IOException {
        Path testLog = Path.of("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {
            "--path", testLog.toString(),
            "--format", "json",
            "--output", "output.json"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        assertTrue(Files.exists(Path.of("output.json")));

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Path.of("output.json"));
    }

    @Test
    void remoteFileProcessingTest() {
        String[] args = {
            "--path",
                    "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs",
            "--format", "json",
            "--output", "output.json"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        try {
            Files.deleteIfExists(Path.of("output.json"));
        } catch (IOException e) {
        }
    }

    @Test
    void localFileProcessingAndFilteringTest() throws IOException {
        Path testLog = Path.of("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {
            "--path", testLog.toString(),
            "--format", "json",
            "--output", "output.json",
            "--from", "2025-05-22",
            "--to", "2025-05-31"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Path.of("output.json"));
    }

    @Test
    void damagedLocalFileProcessingTest() throws IOException {
        Path testLog = Path.of("damaged.log");
        Files.writeString(testLog, "invalid log line");

        String[] args = {
            "--path", testLog.toString(),
            "--format", "json",
            "--output", "output.json"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(0, exitCode);

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Path.of("output.json"));
    }
}
