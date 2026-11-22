
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SneakerAPI {

    private final String apiKey;
    private final HttpClient client;

    // Constructor
    public SneakerAPI() {

        apiKey = System.getenv("STOCKX_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "StockX API key not found!"
            );
        }

        client = HttpClient.newHttpClient();
    }

    // Search StockX sneaker catalog
    public String searchSneakers(String search) throws Exception {

        String encodedSearch = URLEncoder.encode(
                search,
                StandardCharsets.UTF_8
        );

        String url = "https://api.stockx.com/v2/catalog/search"
                + "?query=" + encodedSearch
                + "&pageNumber=1&pageSize=10";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("x-api-key", apiKey)
                .header("Authorization",
                        "Bearer " + StockXAuthentication.getAccessToken())
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return response.body();
    }
}