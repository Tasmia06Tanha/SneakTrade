import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Handles OAuth2 authentication with the StockX API.
 * Manages the authorization flow, including starting a local callback server,
 * exchanging authorization codes for access tokens, and providing access to tokens.
 */
public class StockXAuthentication {

    /** The authorization code received from StockX OAuth callback */
    private static String authorizationCode;

    /** The access token for authenticated API requests (volatile for thread safety) */
    private static volatile String accessToken;
    /** The refresh token for obtaining new access tokens */
    private static String refreshToken;

    /** The HTTP response status from the token exchange request */
    private static int tokenResponseStatus;
    /** Flag indicating if the token exchange was successful */
    private static boolean tokenRequestSuccessful;
    /** The raw response body from the token exchange request */
    private static String tokenResponseBody;

    /**
     * Main entry point that starts the OAuth2 authentication flow.
     * Retrieves environment variables, starts a local HTTP server on port 8080
     * to handle the OAuth callback, and waits for the authorization code.
     *
     * @param args command line arguments (not used)
     * @throws Exception if server creation or startup fails
     */
    public static void main(String[] args) throws Exception {

        // Retrieve environment variables
        String apiKey = System.getenv("STOCKX_API_KEY");
        String clientId = System.getenv("STOCKX_CLIENT_ID");
        String clientSecret = System.getenv("STOCKX_CLIENT_SECRET");
        String redirectUri = System.getenv("STOCKX_REDIRECT_URI");

        // Verify environment variables
        boolean apiKeyFound = apiKey != null;
        boolean clientIdFound = clientId != null;
        boolean clientSecretFound = clientSecret != null;
        boolean redirectUriFound = redirectUri != null;

        // Create callback server
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        server.createContext("/callback", exchange -> {

            URI requestURI = exchange.getRequestURI();

            String query = requestURI.getRawQuery();

            // Extract authorization code
            if (query != null) {

                authorizationCode = Arrays.stream(query.split("&"))
                        .filter(parameter -> parameter.startsWith("code="))
                        .map(parameter -> URLDecoder.decode(
                                parameter.substring(5),
                                StandardCharsets.UTF_8))
                        .findFirst()
                        .orElse(null);
            }


            boolean codeReceived = authorizationCode != null;

            // Exchange authorization code for tokens
            if (codeReceived) {

                try {
                    exchangeAuthorizationCode();

                } catch (Exception e) {
                    tokenResponseStatus = -1;
                    tokenRequestSuccessful = false;
                }
            }

            // Respond to browser
            String response;

            if (tokenRequestSuccessful) {
                response = "SneakTrade successfully authenticated with StockX!"
                        + " HTTP Status: " + tokenResponseStatus;

            } else if (codeReceived) {
                response = "Authorization code received, but token exchange failed."
                        + " HTTP Status: " + tokenResponseStatus;

            } else {
                response = "No authorization code found.";
            }

            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/plain; charset=UTF-8");

            exchange.sendResponseHeaders(200, responseBytes.length);

            exchange.getResponseBody().write(responseBytes);

            exchange.close();
        });

        // Start callback server
        server.start();

        boolean serverRunning = server != null;
    }

    /**
     * Exchanges the authorization code for an access token and refresh token.
     * Makes a POST request to the StockX OAuth token endpoint with the
     * authorization code, client credentials, and redirect URI.
     *
     * @throws Exception if the HTTP request fails or response parsing fails
     */
    public static void exchangeAuthorizationCode() throws Exception {

        String clientId = System.getenv("STOCKX_CLIENT_ID");
        String clientSecret = System.getenv("STOCKX_CLIENT_SECRET");
        String redirectUri = System.getenv("STOCKX_REDIRECT_URI");

        String tokenUrl = "https://accounts.stockx.com/oauth/token";

        // Build request body
        String requestBody =
                "grant_type=authorization_code" +
                        "&client_id=" + URLEncoder.encode(
                        clientId, StandardCharsets.UTF_8) +
                        "&client_secret=" + URLEncoder.encode(
                        clientSecret, StandardCharsets.UTF_8) +
                        "&code=" + URLEncoder.encode(
                        authorizationCode, StandardCharsets.UTF_8) +
                        "&redirect_uri=" + URLEncoder.encode(
                        redirectUri, StandardCharsets.UTF_8);

        // Build HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(tokenUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // Send request
        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Store response information
        tokenResponseStatus = response.statusCode();

        tokenRequestSuccessful = tokenResponseStatus == 200;

        tokenResponseBody = response.body();

        if (tokenRequestSuccessful) {

            ObjectMapper mapper = new ObjectMapper();

            JsonNode jsonResponse = mapper.readTree(tokenResponseBody);

            accessToken = jsonResponse.get("access_token").asText();

            refreshToken = jsonResponse.get("refresh_token").asText();
        }

    }
    /**
     * Returns the current access token for authenticated API requests.
     *
     * @return the access token, or null if authentication has not completed
     */
    public static String getAccessToken() {
        return accessToken;
    }

}



