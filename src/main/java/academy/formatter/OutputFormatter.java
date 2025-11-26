package academy.formatter;

import academy.model.Stats;

public interface OutputFormatter {
    String format(Stats stats);

    String getFileExtension();
}
