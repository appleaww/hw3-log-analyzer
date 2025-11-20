package academy.processor;

import academy.filter.DateRangeFilter;
import academy.model.LogEntry;
import academy.source.LogSource;
import academy.util.LogParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.List;

public class LogProcessor {
    private static final Logger logger = LogManager.getLogger(LogProcessor.class);

    private final LogParser parser;
    private final DateRangeFilter filter;

    public LogProcessor(LogParser parser, DateRangeFilter filter) {
        this.parser = parser;
        this.filter = filter;
    }

    public void process(List<LogSource> sources, StatsCollector collector) throws IOException {
        for (LogSource source : sources) {
            processSource(source, collector);
        }
    }

    private void processSource(LogSource source, StatsCollector collector) throws IOException {
        logger.info("Processing: {}", source.getIdentifier());

        try (var lines = source.openStream()) {
            lines.forEach(line -> processLine(line, collector));
        }
    }

    private void processLine(String line, StatsCollector collector) {
        try {
            LogEntry entry = parser.parse(line);
            if (entry != null && filter.accept(entry)) {
                collector.add(entry);
            }
        } catch (Exception e) {
            logger.warn("Invalid log line: {}", line);
        }
    }
}
