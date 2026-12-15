import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Provides access to the StockX sneaker catalog search API.
 *
 * <p>This class authenticates catalog requests with the configured StockX API key
 * and a valid OAuth access token supplied by {@link StockXAuthentication}. It also
 * converts JSON catalog responses into {@link StockXProduct} objects for use by
 * {@link SneakTradeApp}.</p>
 */
public class SneakerAPI {

    /** The StockX API key loaded from the application environment. */
    private final String apiKey;

    /** The HTTP client used to send StockX API requests. */
    private final HttpClient client;

    /**
     * Creates a StockX API client using the configured environment.
     *
     * @throws IllegalStateException if the StockX API key environment variable is
     *         missing or blank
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
     * Searches the StockX catalog for products matching the supplied query.
     *
     * @param search the search text, such as a barcode value, SKU, or product name
     * @return the raw JSON response body returned by the StockX catalog endpoint
     * @throws Exception if the request cannot be built or sent, the HTTP client is
     *         interrupted, or a valid StockX access token cannot be obtained
     */
    public String searchSneakers(String search) throws Exception {

        String encodedSearch = URLEncoder.encode(
                search,
                StandardCharsets.UTF_8
        );

        String url = "https://api.stockx.com/v2/catalog/search"
                + "?query=" + encodedSearch
                + "&pageNumber=1&pageSize=1";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("x-api-key", apiKey)
                .header("Authorization",
                        "Bearer " + StockXAuthentication.getValidAccessToken())
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Check HTTP response
        int responseStatus = response.statusCode();
        String responseBody = response.body();

        return responseBody;
    }

    /**
     * Runs a manual StockX catalog search for API development and debugging.
     *
     * @param args command-line arguments; not used by this test harness
     * @throws Exception if authentication, the API request, or response parsing
     *         fails
     */
    public static void main(String[] args) throws Exception {

        // Step 1: Authenticate with StockX
        StockXAuthentication.startAuthentication();

        // Step 2: Create SneakerAPI object
        SneakerAPI sneakerAPI = new SneakerAPI();

        // Step 3: Search for sneaker using barcode
        String result = sneakerAPI.searchSneakers("Nike Air Force 1");
        List<StockXProduct> products =
                sneakerAPI.parseProducts(result);
        StockXProduct firstProduct = products.get(0);

        // Step 4: Store API response for debugger inspection
        String testResult = result;
    }

    /**
     * Parses a StockX catalog JSON response into product objects.
     *
     * @param responseBody the JSON response returned by {@link #searchSneakers}
     * @return a list of {@link StockXProduct} objects; an empty list is returned
     *         when the response contains no products
     * @throws Exception if the response body cannot be parsed as JSON
     */
    public List<StockXProduct> parseProducts(String responseBody)
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(responseBody);

        JsonNode products = root.path("products");

        List<StockXProduct> sneakerList = new ArrayList<>();

        for (JsonNode product : products) {

            StockXProduct sneaker = new StockXProduct();

            sneaker.setProductId(product.path("productId").asText());
            sneaker.setBrand(product.path("brand").asText());
            sneaker.setStyleId(product.path("styleId").asText());
            sneaker.setTitle(product.path("title").asText());

            JsonNode attributes = product.path("productAttributes");

            sneaker.setColorway(attributes.path("colorway").asText());
            sneaker.setGender(attributes.path("gender").asText());
            sneaker.setReleaseDate(attributes.path("releaseDate").asText());
            sneaker.setRetailPrice(attributes.path("retailPrice").asDouble());

            sneakerList.add(sneaker);
        }

        return sneakerList;
    }


}
