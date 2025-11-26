package academy.output;

import academy.formatter.OutputFormatter;
import academy.model.Stats;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileOutputWriter {
    private static final Logger logger = LogManager.getLogger(FileOutputWriter.class);

    private final OutputFormatter formatter;

    public FileOutputWriter(OutputFormatter formatter) {
        this.formatter = formatter;
    }

    public void write(Stats stats, String outputPath) throws IOException {
        String content = formatter.format(stats);
        Path path = Path.of(outputPath);

        Files.writeString(path, content);
        logger.info("Output written to: {}", outputPath);
    }
}
