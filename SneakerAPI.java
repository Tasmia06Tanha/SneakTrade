
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
/**
 * Handles API interactions with the StockX sneaker marketplace.
 * Provides functionality to search for sneakers in the StockX catalog.
 */
public class SneakerAPI {

    /** The StockX API key retrieved from environment variables */
    private final String apiKey;
    /** The HTTP client used for making API requests */
    private final HttpClient client;

    /**
     * Constructs a new SneakerAPI instance.
     * Retrieves the StockX API key from the STOCKX_API_KEY environment variable.
     * Throws an IllegalStateException if the API key is not found.
     */
    public SneakerAPI() {

        apiKey = System.getenv("STOCKX_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "StockX API key not found!"
            );
        }

        client = HttpClient.newHttpClient();
    }

    /**
     * Searches the StockX sneaker catalog for sneakers matching the given query.
     *
     * @param search the search query string
     * @return the JSON response body from the StockX API
     * @throws Exception if the HTTP request fails
     */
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
