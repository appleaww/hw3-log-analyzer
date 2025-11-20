package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    @Test
    void test1() {
        String[] args = {"--format", "json", "--output", "output.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(2, exitCode);
    }

    @Test
    void test2() {
        String[] args = {"--path", "file.txt", "--output", "output.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"json", "markdown", "adoc"})
    void test3(String format) {
        String[] args = {"--path", "file.txt", "--format", format};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "txt", "html"})
    void test4(String format) {
        String[] args = {"--path", "file.txt", "--format", format, "--output", "output." + format};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
    }

    @Test
    void test5() throws IOException {
        Path existing = Path.of("existing.json");
        Files.createFile(existing);
        String[] args = {"--path", "file.txt", "--format", "json", "--output", "existing.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
        Files.delete(existing);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--from 2025.01.01", "--to 2025.01.01"})
    void test6(String invalidDate) {
        String[] args = ("--path file.txt --format json --output output.json " + invalidDate).split(" ");
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
    }

    @Test
    void test7() {
        String[] args = {
            "--path",
            "file.txt",
            "--format",
            "json",
            "--output",
            "output.json",
            "--from",
            "2025-01-02",
            "--to",
            "2025-01-01"
        };
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {".txt", ".html", ".invalid"})
    void test8(String ext) {
        String[] args = {"--path", "file" + ext, "--format", "json", "--output", "output.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"nonexistent.txt", "http://invalid.url/log"})
    void test9(String path) {
        String[] args = {"--path", path, "--format", "json", "--output", "output.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(1, exitCode);
    }

    @Test
    void test10() {
        String[] args = {"--path", "file.txt", "--format", "json", "--output", "output.json", "--custom", "arg"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertEquals(2, exitCode);
    }
}
