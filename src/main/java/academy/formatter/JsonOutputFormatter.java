package academy.formatter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class JsonOutputFormatter implements OutputFormatter {
    private final ObjectMapper objectMapper;

    public JsonOutputFormatter() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String format(Map<String, Object> stats) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(stats);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to format JSON", e);
        }
    }

    @Override
    public String getFileExtension() {
        return ".json";
    }
}
