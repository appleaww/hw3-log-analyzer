package academy.source;

import java.io.IOException;
import java.util.stream.Stream;

public interface LogSource {
    Stream<String> openStream() throws IOException;

    String getIdentifier();

    boolean isAvailable();
}
