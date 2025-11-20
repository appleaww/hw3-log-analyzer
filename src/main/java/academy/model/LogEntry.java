package academy.model;

import java.time.LocalDate;

public record LogEntry(LocalDate date, int status, long bodyBytes, String resource, String protocol) {}
