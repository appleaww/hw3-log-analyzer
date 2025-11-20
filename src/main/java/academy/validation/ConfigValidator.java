package academy.validation;

import academy.formatter.OutputFormatter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ConfigValidator {

    public void validateOutputPath(String outputPath, OutputFormatter formatter) {
        Path out = Paths.get(outputPath);

        if (Files.exists(out)) {
            throw new IllegalArgumentException("Output file already exists: " + outputPath);
        }

        Path parent = out.getParent();
        if (parent != null && !Files.isWritable(parent)) {
            throw new IllegalArgumentException("Output directory not writable: " + parent);
        }

        String expectedExt = formatter.getFileExtension();
        if (!outputPath.endsWith(expectedExt)) {
            throw new IllegalArgumentException(
                "Output file extension must be " + expectedExt + " for selected format"
            );
        }
    }

    public LocalDate validateDate(String dateStr, String paramName) {
        if (dateStr == null) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(dateStr);
            LocalDate now = LocalDate.now();

            if (date.isAfter(now)) {
                throw new IllegalArgumentException(
                    paramName + " date cannot be in the future"
                );
            }

            return date;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid " + paramName + " date format: " + dateStr
            );
        }
    }

    public void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && !from.isBefore(to)) {
            throw new IllegalArgumentException("--from must be before --to");
        }
    }
}
