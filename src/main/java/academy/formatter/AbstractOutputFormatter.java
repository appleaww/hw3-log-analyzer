package academy.formatter;

import java.util.List;
import java.util.Map;

public abstract class AbstractOutputFormatter implements OutputFormatter {

    protected void appendRequestsPerDateIfPresent(Map<String, Object> stats, StringBuilder sb) {
        if (!stats.containsKey("requestsPerDate")) {
            return;
        }

        appendRequestsPerDateHeader(sb);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> dates = (List<Map<String, Object>>) stats.get("requestsPerDate");
        for (Map<String, Object> d : dates) {
            appendRequestsPerDateRow(sb, d);
        }

        appendRequestsPerDateFooter(sb);
    }

    protected void appendUniqueProtocolsIfPresent(Map<String, Object> stats, StringBuilder sb) {
        if (!stats.containsKey("uniqueProtocols")) {
            return;
        }

        appendUniqueProtocolsHeader(sb);

        @SuppressWarnings("unchecked")
        List<String> protocols = (List<String>) stats.get("uniqueProtocols");
        appendUniqueProtocolsContent(sb, protocols);
    }

    protected abstract void appendRequestsPerDateHeader(StringBuilder sb);

    protected abstract void appendRequestsPerDateRow(StringBuilder sb, Map<String, Object> dateData);

    protected abstract void appendRequestsPerDateFooter(StringBuilder sb);

    protected abstract void appendUniqueProtocolsHeader(StringBuilder sb);

    protected abstract void appendUniqueProtocolsContent(StringBuilder sb, List<String> protocols);
}
