package academy.formatter;

import java.util.Map;

public interface OutputFormatter {
    String format(Map<String, Object> stats);

    String getFileExtension();
}
