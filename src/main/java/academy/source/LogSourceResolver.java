package academy.source;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LogSourceResolver {

    public List<LogSource> resolve(List<String> pathPatterns) {
        List<LogSource> sources = new ArrayList<>();

        for (String pattern : pathPatterns) {
            if (isUrl(pattern)) {
                sources.add(new RemoteLogSource(pattern));
            } else if (pattern.contains("*")) {
                sources.addAll(resolveGlob(pattern));
            } else {
                sources.add(resolveLocalFile(pattern));
            }
        }
        sources.sort(Comparator.comparing(LogSource::getIdentifier));
        return sources;
    }

    private boolean isUrl(String path) {
        return path.startsWith("http://") || path.startsWith("https://");
    }

    private List<LogSource> resolveGlob(String pattern) {
        List<LogSource> sources = new ArrayList<>();
        Path path = Path.of(pattern);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);
        Path searchDir = path.getParent() != null ? path.getParent() : Path.of(".");

        try {
            Files.walkFileTree(searchDir, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (matcher.matches(file)) {
                        sources.add(new LocalFileLogSource(file));
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new IllegalArgumentException("Error resolving glob: " + pattern, e);
        }

        return sources;
    }

    private LogSource resolveLocalFile(String pathStr) {
        Path path = Path.of(pathStr);

        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File not found: " + pathStr);
        }

        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Not a regular file: " + pathStr);
        }

        return new LocalFileLogSource(path);
    }

    public boolean isValidLogFile(Path path) {
        if (path == null) {
            return false;
        }
        Path fileNamePath = path.getFileName();
        if (fileNamePath == null) {
            return false;
        }
        String name = fileNamePath.toString();
        return name.endsWith(".log") || name.endsWith(".txt");
    }
}
