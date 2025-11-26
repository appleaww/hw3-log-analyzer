package academy.formatter;

import academy.model.Stats;
import java.util.List;
import java.util.Map;

public abstract class AbstractOutputFormatter implements OutputFormatter {

    protected void appendRequestsPerDateIfPresent(Stats stats, StringBuilder sb) {
        List<Map<String, Object>> dates = stats.getRequestsPerDate();
        if (dates == null) {
            return;
        }

        appendRequestsPerDateHeader(sb);

        for (Map<String, Object> d : dates) {
            appendRequestsPerDateRow(sb, d);
        }

        appendRequestsPerDateFooter(sb);
    }

    protected void appendUniqueProtocolsIfPresent(Stats stats, StringBuilder sb) {
        List<String> protocols = stats.getUniqueProtocols();
        if (protocols == null || protocols.isEmpty()) {
            return;
        }

        appendUniqueProtocolsHeader(sb);

        appendUniqueProtocolsContent(sb, protocols);
    }

    protected abstract void appendRequestsPerDateHeader(StringBuilder sb);

    protected abstract void appendRequestsPerDateRow(StringBuilder sb, Map<String, Object> dateData);

    protected abstract void appendRequestsPerDateFooter(StringBuilder sb);

    protected abstract void appendUniqueProtocolsHeader(StringBuilder sb);

    protected abstract void appendUniqueProtocolsContent(StringBuilder sb, List<String> protocols);
}
