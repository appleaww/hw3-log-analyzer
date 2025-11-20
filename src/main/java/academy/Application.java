package academy;

import academy.filter.DateRangeFilter;
import academy.formatter.OutputFormatter;
import academy.formatter.OutputFormatterFactory;
import academy.output.OutputWriter;
import academy.processor.BasicStatsCollector;
import academy.processor.LogProcessor;
import academy.processor.StatsCollector;
import academy.source.LogSource;
import academy.source.LogSourceResolver;
import academy.util.LogParser;
import academy.validation.ConfigValidator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "log-analyzer", version = "1.0", mixinStandardHelpOptions = true, description = "NGINX Log Analyzer")
public class Application implements Runnable {

    private static final Logger logger = LogManager.getLogger(Application.class);

    @Option(
            names = {"-p", "--path"},
            required = true,
            split = ",",
            description = "Path(s) to NGINX log file(s) (local paths, globs, or URLs)")
    private List<String> paths;

    @Option(
            names = {"-f", "--format"},
            required = true,
            description = "Output format: json, markdown, adoc")
    private String format;

    @Option(
            names = {"-o", "--output"},
            required = true,
            description = "Path to output file")
    private String outputPath;

    @Option(
            names = {"--from"},
            description = "Start date in ISO8601 format")
    private String fromDateStr;

    @Option(
            names = {"--to"},
            description = "End date in ISO8601 format")
    private String toDateStr;

    private final OutputFormatterFactory formatterFactory;
    private final LogSourceResolver sourceResolver;
    private final ConfigValidator validator;

    public Application() {
        this.formatterFactory = new OutputFormatterFactory();
        this.sourceResolver = new LogSourceResolver();
        this.validator = new ConfigValidator();
    }

    public Application(
            OutputFormatterFactory formatterFactory, LogSourceResolver sourceResolver, ConfigValidator validator) {
        this.formatterFactory = formatterFactory;
        this.sourceResolver = sourceResolver;
        this.validator = validator;
    }

    private static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());

        cmd.setParameterExceptionHandler((ex, args1) -> {
            System.err.println(ex.getMessage());
            ex.getCommandLine().usage(System.err);
            return 2;
        });

        cmd.setExecutionExceptionHandler((ex, cmdLine, parseResult) -> {
            Throwable cause = ex;
            while (cause != null) {
                if (cause instanceof ValidationException) {
                    return 2;
                }
                cause = cause.getCause();
            }
            System.err.println("Unexpected error: " + ex.getMessage());
            ex.printStackTrace();
            return 1;
        });

        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        try {
            logger.info("Starting log analysis with paths: {}", paths);

            OutputFormatter formatter = formatterFactory.getFormatter(format);
            validator.validateOutputPath(outputPath, formatter);

            LocalDate fromDate = validator.validateDate(fromDateStr, "--from");
            LocalDate toDate = validator.validateDate(toDateStr, "--to");
            validator.validateDateRange(fromDate, toDate);

            List<LogSource> sources = sourceResolver.resolve(paths);
            logger.info("Resolved {} sources", sources.size());

            if (sources.isEmpty()) {
                throw new IllegalArgumentException("No valid log sources found");
            }
            List<String> sourceIdentifiers = new ArrayList<>();
            for (LogSource source : sources) {
                String id = source.getIdentifier();
                int lastSeparator = Math.max(id.lastIndexOf('/'), id.lastIndexOf('\\'));
                String fileName = lastSeparator >= 0 ? id.substring(lastSeparator + 1) : id;
                sourceIdentifiers.add(fileName);
                logger.info("Will process file: {}", fileName);
            }

            Collections.sort(sourceIdentifiers);

            DateRangeFilter filter = new DateRangeFilter(fromDate, toDate);
            StatsCollector collector = new BasicStatsCollector();
            LogProcessor processor = new LogProcessor(new LogParser(), filter);

            processor.process(sources, collector);

            Map<String, Object> stats = collector.getStats();
            stats.put("files", sourceIdentifiers);

            logger.info("Collected stats: totalRequests={}", stats.get("totalRequestsCount"));

            OutputWriter writer = new OutputWriter(formatter);
            writer.write(stats, outputPath);

            logger.info("Analysis completed successfully.");

        } catch (IllegalArgumentException e) {
            logger.error("Invalid usage: {}", e.getMessage());
            throw new ValidationException(e.getMessage());
        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            throw new RuntimeException(e.getMessage());
        }
    }
}
