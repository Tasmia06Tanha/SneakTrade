/**
 * Main entry point for the SneakTrade application.
 * Demonstrates sneaker object creation, StockX OAuth authentication,
 * and API search functionality.
 */
public class Main {

    /**
     * Main method that runs the SneakTrade application.
     * Creates a Puma sneaker object, initiates StockX authentication,
     * waits for the access token, and performs a sneaker search.
     *
     * @param args command line arguments (not used)
     * @throws Exception if authentication fails, times out, or API request fails
     */
    public static void main(String[] args) throws Exception {

        // Create a sneaker object
        Sneaker sneaker6 = new Puma(
                "MB.03",
                9.0,
                "LaMelo Ball Galaxy",
                "Excellent"
        );

        String pumaInfo = sneaker6.toString();

        // Start StockX authentication server
        StockXAuthentication.main(args);

        // Wait for StockX authentication
        String token = null;

        long startTime = System.currentTimeMillis();

        while (token == null || token.isBlank()) {

            token = StockXAuthentication.getAccessToken();

            if (System.currentTimeMillis() - startTime > 120000) {
                throw new IllegalStateException(
                        "StockX authentication timed out."
                );
            }

            Thread.sleep(500);
        }

        boolean tokenExists = true;

        // Create StockX API object
        SneakerAPI sneakerAPI = new SneakerAPI();

        // Search StockX sneaker catalog
        String searchResults =
                sneakerAPI.searchSneakers("Nike Dunk Low");

        boolean resultsReceived =
                searchResults != null && !searchResults.isBlank();
    }
}

