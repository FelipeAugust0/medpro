import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

class DownloadMaven {
    public static void main(String[] args) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(args[0]))
            .timeout(Duration.ofMinutes(2)).GET().build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(request, HttpResponse.BodyHandlers.ofFile(Path.of(args[1])));
            if (response.statusCode() != 200)
                throw new IllegalStateException("Maven download returned HTTP " + response.statusCode());
        }
    }
}
