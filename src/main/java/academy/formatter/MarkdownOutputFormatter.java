package academy.formatter;

import java.util.List;
import java.util.Map;

public class MarkdownOutputFormatter extends AbstractOutputFormatter {

    @Override
    public String format(Map<String, Object> stats) {
        StringBuilder sb = new StringBuilder();

        sb.append("#### General Information\n\n");
        sb.append("| Metric | Value |\n");
        sb.append("|-|-|\n");

        @SuppressWarnings("unchecked")
        List<String> files = (List<String>) stats.get("files");
        sb.append("| File(s) | ").append(String.join(", ", files)).append(" |\n");
        sb.append("| Total Requests | ").append(stats.get("totalRequestsCount")).append(" |\n");

        @SuppressWarnings("unchecked")
        Map<String, Object> sizes = (Map<String, Object>) stats.get("responseSizeInBytes");
        sb.append("| Average Response Size | ").append(sizes.get("average")).append(" |\n");
        sb.append("| Max Response Size | ").append(sizes.get("max")).append(" |\n");
        sb.append("| 95p Response Size | ").append(sizes.get("p95")).append(" |\n\n");

        sb.append("#### Requested Resources\n\n");
        sb.append("| Resource | Count |\n");
        sb.append("|-|-|\n");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> resources = (List<Map<String, Object>>) stats.get("resources");
        for (Map<String, Object> res : resources) {
            sb.append("| ")
                    .append(escapeMarkdown((String) res.get("resource")))
                    .append(" | ")
                    .append(res.get("totalRequestsCount"))
                    .append(" |\n");
        }
        sb.append("\n");

        sb.append("#### Response Codes\n\n");
        sb.append("| Code | Count |\n");
        sb.append("|-|-|\n");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> codes = (List<Map<String, Object>>) stats.get("responseCodes");
        for (Map<String, Object> code : codes) {
            sb.append("| ")
                    .append(code.get("code"))
                    .append(" | ")
                    .append(code.get("totalResponsesCount"))
                    .append(" |\n");
        }
        sb.append("\n");

        appendRequestsPerDateIfPresent(stats, sb);
        appendUniqueProtocolsIfPresent(stats, sb);

        return sb.toString();
    }

    @Override
    protected void appendRequestsPerDateHeader(StringBuilder sb) {
        sb.append("#### Requests Per Date\n\n");
        sb.append("| Date | Weekday | Count | Percentage |\n");
        sb.append("|-|-|-|-|\n");
    }

    @Override
    protected void appendRequestsPerDateRow(StringBuilder sb, Map<String, Object> d) {
        sb.append("| ")
                .append(d.get("date"))
                .append(" | ")
                .append(d.get("weekday"))
                .append(" | ")
                .append(d.get("totalRequestsCount"))
                .append(" | ")
                .append(d.get("totalRequestsPercentage"))
                .append(" |\n");
    }

    @Override
    protected void appendRequestsPerDateFooter(StringBuilder sb) {
        sb.append("\n");
    }

    @Override
    protected void appendUniqueProtocolsHeader(StringBuilder sb) {
        sb.append("#### Unique Protocols\n\n");
    }

    @Override
    protected void appendUniqueProtocolsContent(StringBuilder sb, List<String> protocols) {
        sb.append(String.join(", ", protocols)).append("\n");
    }

    @Override
    public String getFileExtension() {
        return ".md";
    }

    private String escapeMarkdown(String text) {
        return text.replace("|", "\\|").replace("\n", " ").replace("\r", " ");
    }
}
