package academy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class ApplicationTest {

    @Test
    void happyPathTest() throws IOException {
        Path testLog = Path.of("test.log");
        Files.writeString(
                testLog,
                "222.222.222.222 - - [20/Nov/2025:20:45:22 +0000] \"GET /downloads/game HTTP/1.1\" 304 0 \"-\" \"Test-Class/1.0)\"");

        String[] args = {
            "--path", testLog.toString(),
            "--format", "json",
            "--output", "output.json"
        };

        CommandLine cmd = new CommandLine(new Application());
        int exitCode = cmd.execute(args);

        assertEquals(0, exitCode);

        Files.deleteIfExists(testLog);
        Files.deleteIfExists(Path.of("output.json"));
    }
}
