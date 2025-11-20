package academy.output;

import academy.formatter.OutputFormatter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class OutputWriter {
    private static final Logger logger = LogManager.getLogger(OutputWriter.class);

    private final OutputFormatter formatter;

    public OutputWriter(OutputFormatter formatter) {
        this.formatter = formatter;
    }

    public void write(Map<String, Object> stats, String outputPath) throws IOException {
        String content = formatter.format(stats);
        Path path = Paths.get(outputPath);

        Files.writeString(path, content);
        logger.info("Output written to: {}", outputPath);
    }
}
