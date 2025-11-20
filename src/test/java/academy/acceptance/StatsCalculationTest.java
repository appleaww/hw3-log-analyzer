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

public class StatsCalculationTest {

    @Test
    void happyPathTest() throws IOException {
        Path testLog = Paths.get("test.log");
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

        String json = Files.readString(Paths.get("output.json"));
        assertTrue(json.contains("\"totalRequestsCount\" : 1"));

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Paths.get("output.json"));
    }
}
