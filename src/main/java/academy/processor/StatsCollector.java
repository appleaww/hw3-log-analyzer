package academy.processor;

import academy.model.LogEntry;
import academy.model.Stats;

public interface StatsCollector {
    void add(LogEntry entry);

    Stats getStats();
}
