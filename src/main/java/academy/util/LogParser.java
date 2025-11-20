package academy.util;

import academy.model.LogEntry;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    private static final Pattern LOG_PATTERN = Pattern.compile(
            "^(\\S+) - (\\S+) \\[([^\\]]+)\\] \"(\\S+) (\\S+) (\\S+)\" (\\d+) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$");
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss X", Locale.ENGLISH);

    public LogEntry parse(String line) {
        Matcher matcher = LOG_PATTERN.matcher(line);
        if (!matcher.matches()) {
            return null;
        }

        String timeLocal = matcher.group(3);
        LocalDateTime timestamp;
        try {
            ZonedDateTime zdt = ZonedDateTime.parse(timeLocal, TIME_FORMATTER);
            timestamp = zdt.toLocalDateTime();
        } catch (DateTimeParseException e) {
            return null;
        }

        String method = matcher.group(4);
        String resource = matcher.group(5);
        String protocol = matcher.group(6);

        int status = Integer.parseInt(matcher.group(7));
        long bodyBytes = Long.parseLong(matcher.group(8));

        return new LogEntry(timestamp.toLocalDate(), status, bodyBytes, resource, protocol);
    }
}
