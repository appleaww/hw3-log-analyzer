package academy.source;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class LocalFileLogSource implements LogSource {
    private final Path path;

    public LocalFileLogSource(Path path) {
        this.path = path;
    }

    @Override
    public Stream<String> openStream() throws IOException {
        return Files.lines(path);
    }

    @Override
    public String getIdentifier() {
        return path.toString();
    }

    @Override
    public boolean isAvailable() {
        return Files.exists(path) && Files.isReadable(path);
    }
}
