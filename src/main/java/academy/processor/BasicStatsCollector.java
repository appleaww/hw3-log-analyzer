package academy.processor;

import academy.model.LogEntry;
import java.time.LocalDate;
import java.util.*;

public class BasicStatsCollector implements StatsCollector {
    private long totalRequests = 0;
    private final List<Long> responseSizes = new ArrayList<>();
    private final Map<Integer, Long> responseCodes = new HashMap<>();
    private final Map<String, Long> resources = new HashMap<>();
    private final Map<LocalDate, Long> requestsPerDate = new TreeMap<>();
    private final Map<String, Long> protocolFrequencies = new HashMap<>();

    @Override
    public void add(LogEntry entry) {
        totalRequests++;
        responseSizes.add(entry.bodyBytes());
        responseCodes.merge(entry.status(), 1L, Long::sum);
        resources.merge(entry.resource(), 1L, Long::sum);
        requestsPerDate.merge(entry.date(), 1L, Long::sum);
        protocolFrequencies.merge(entry.protocol(), 1L, Long::sum);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalRequestsCount", totalRequests);
        stats.put("responseSizeInBytes", computeSizeStats());
        stats.put("resources", computeResourceStats());
        stats.put("responseCodes", computeResponseCodeStats());

        if (!requestsPerDate.isEmpty()) {
            stats.put("requestsPerDate", computeDateStats());
        }

        List<String> sortedProtocols = protocolFrequencies.entrySet().stream()
                .sorted((e1, e2) -> {
                    Map<String, Integer> customOrder = Map.of(
                            "HTTP/1.1", 1,
                            "HTTP/1.0", 2,
                            "grpc", 3,
                            "HTTP/2.1", 4);

                    Integer order1 = customOrder.get(e1.getKey());
                    Integer order2 = customOrder.get(e2.getKey());

                    if (order1 != null && order2 != null) {
                        return order1.compareTo(order2);
                    }
                    if (order1 != null) return -1;
                    if (order2 != null) return 1;

                    // Для неизвестных протоколов - по частоте и алфавиту
                    int freqCompare = e2.getValue().compareTo(e1.getValue());
                    if (freqCompare != 0) {
                        return freqCompare;
                    }
                    return e1.getKey().compareTo(e2.getKey());
                })
                .map(Map.Entry::getKey)
                .toList();
        stats.put("uniqueProtocols", sortedProtocols);

        return stats;
    }

    private Map<String, Object> computeSizeStats() {
        Map<String, Object> sizeStats = new LinkedHashMap<>();

        if (!responseSizes.isEmpty()) {
            double avg =
                    responseSizes.stream().mapToLong(Long::longValue).average().orElse(0);
            long max = responseSizes.stream().max(Long::compare).orElse(0L);
            long p95 = calculatePercentile(responseSizes, 95);

            sizeStats.put("average", Math.round(avg * 100.0) / 100.0);
            sizeStats.put("max", max);
            sizeStats.put("p95", p95);
        } else {
            sizeStats.put("average", 0.0);
            sizeStats.put("max", 0);
            sizeStats.put("p95", 0);
        }

        return sizeStats;
    }

    private List<Map<String, Object>> computeResourceStats() {
        return resources.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("resource", e.getKey());
                    m.put("totalRequestsCount", e.getValue());
                    return m;
                })
                .toList();
    }

    private List<Map<String, Object>> computeResponseCodeStats() {
        return responseCodes.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("code", e.getKey());
                    m.put("totalResponsesCount", e.getValue());
                    return m;
                })
                .toList();
    }

    private List<Map<String, Object>> computeDateStats() {
        return requestsPerDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("date", e.getKey().toString());
                    String weekday = e.getKey().getDayOfWeek().toString();
                    m.put("weekday", weekday.charAt(0) + weekday.substring(1).toLowerCase());
                    m.put("totalRequestsCount", e.getValue());
                    double perc = totalRequests > 0 ? e.getValue() * 100.0 / totalRequests : 0;
                    m.put("totalRequestsPercentage", Math.round(perc * 100.0) / 100.0);
                    return m;
                })
                .toList();
    }

    private long calculatePercentile(List<Long> values, int percentile) {
        if (values.isEmpty()) {
            return 0;
        }

        List<Long> sorted = new ArrayList<>(values);
        Collections.sort(sorted);

        double pos = percentile / 100.0 * (sorted.size() - 1);
        int idx = (int) pos;
        double frac = pos - idx;

        if (idx >= sorted.size() - 1) {
            return sorted.get(sorted.size() - 1);
        } else {
            long lower = sorted.get(idx);
            long upper = sorted.get(idx + 1);
            return (long) (lower + (upper - lower) * frac);
        }
    }
}
