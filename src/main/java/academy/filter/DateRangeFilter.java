package academy.filter;

import academy.model.LogEntry;

import java.time.LocalDate;

public class DateRangeFilter {
    private final LocalDate from;
    private final LocalDate to;

    public DateRangeFilter(LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
    }

    public boolean accept(LogEntry entry) {
        if (from != null && entry.date().isBefore(from)) {
            return false;
        }
        if (to != null && entry.date().isAfter(to)) {
            return false;
        }
        return true;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }
}
