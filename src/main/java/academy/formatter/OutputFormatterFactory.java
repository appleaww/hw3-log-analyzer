package academy.formatter;

import java.util.HashMap;
import java.util.Map;

public class OutputFormatterFactory {
    private final Map<String, OutputFormatter> formatters = new HashMap<>();

    public OutputFormatterFactory() {
        register("json", new JsonOutputFormatter());
        register("markdown", new MarkdownOutputFormatter());
        register("adoc", new AdocOutputFormatter());
    }

    public void register(String formatName, OutputFormatter formatter) {
        formatters.put(formatName.toLowerCase(), formatter);
    }

    public OutputFormatter getFormatter(String formatName) {
        OutputFormatter formatter = formatters.get(formatName.toLowerCase());
        if (formatter == null) {
            throw new IllegalArgumentException("Unsupported format: " + formatName);
        }
        return formatter;
    }

    public boolean isSupported(String formatName) {
        return formatters.containsKey(formatName.toLowerCase());
    }
}
