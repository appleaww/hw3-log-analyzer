package academy.processor;

import academy.model.LogEntry;
import java.util.Map;

public interface StatsCollector {
    void add(LogEntry entry);

    Map<String, Object> getStats();
}
