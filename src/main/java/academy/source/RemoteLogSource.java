package academy.source;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.stream.Stream;

public class RemoteLogSource implements LogSource {
    private final String url;
    private final HttpClient httpClient;

    public RemoteLogSource(String url) {
        this.url = url;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();
    }

    @Override
    public Stream<String> openStream() throws IOException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .build();

        try {
            HttpResponse<BufferedReader> response = httpClient.send(
                request,
                responseInfo -> HttpResponse.BodySubscribers.mapping(
                    HttpResponse.BodySubscribers.ofInputStream(),
                    is -> new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                )
            );

            if (response.statusCode() == 404) {
                throw new IOException("Remote file not found: " + url);
            }
            if (response.statusCode() != 200) {
                throw new IOException("Failed to fetch remote file: " + url +
                    ", status: " + response.statusCode());
            }

            return response.body().lines();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", e);
        }
    }

    @Override
    public String getIdentifier() {
        return url;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
