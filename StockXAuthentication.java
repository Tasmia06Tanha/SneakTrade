
import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.awt.Desktop;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;

import java.nio.charset.StandardCharsets;

import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Manages OAuth 2.0 authentication with the StockX API.
 *
 * <p>This class coordinates the authorization-code flow, including a temporary
 * local callback server, browser authorization, token exchange, token refresh,
 * and expiration checks. {@link SneakerAPI} uses the resulting access token when
 * making authenticated StockX catalog requests.</p>
 */
public class StockXAuthentication {

    /** The authorization code returned by StockX during the OAuth callback. */
    private static String authorizationCode;

    /** The current StockX OAuth access token. */
    private static volatile String accessToken;

    /** The StockX OAuth refresh token used to obtain new access tokens. */
    private static String refreshToken;

    /** The HTTP status code from the most recent token request. */
    private static int tokenResponseStatus;

    /** Whether the most recent token request completed successfully. */
    private static boolean tokenRequestSuccessful;

    /** The response body returned by the most recent token request. */
    private static String tokenResponseBody;

    /** The temporary local HTTP server used for the OAuth callback. */
    private static HttpServer server;

    /** The random OAuth state value used to validate the callback request. */
    private static String expectedState;

    /** Coordinates completion of the asynchronous OAuth callback. */
    private static final CountDownLatch authenticationLatch =
            new CountDownLatch(1);

    /** The HTTP client used for StockX token requests. */
    private static final HttpClient client =
            HttpClient.newHttpClient();

    /** The JSON mapper used to parse StockX token responses. */
    private static final ObjectMapper mapper =
            new ObjectMapper();

    /** The epoch time, in milliseconds, when the current access token expires. */
    private static long tokenExpirationTime;

    /**
     * Runs a manual StockX authentication test.
     *
     * @param args command-line arguments; not used by this test harness
     * @throws Exception if StockX authentication fails
     */
    public static void main(String[] args) throws Exception {

        startAuthentication();

        boolean authenticated = isAuthenticated();
    }

    /**
     * Starts the StockX OAuth authorization flow when no valid token is available.
     *
     * <p>The method verifies the required StockX environment variables, starts a
     * temporary callback server on port 8080, opens the StockX authorization page,
     * waits for the callback, exchanges the authorization code for tokens, and
     * stops the callback server.</p>
     *
     * @throws IllegalStateException if required environment variables are missing,
     *         authorization times out, or authentication is unsuccessful
     * @throws Exception if the callback server, browser, HTTP request, or token
     *         processing fails
     */
    public static void startAuthentication() throws Exception {

        // Retrieve environment variables
        String apiKey = System.getenv("STOCKX_API_KEY");
        String clientId = System.getenv("STOCKX_CLIENT_ID");
        String clientSecret = System.getenv("STOCKX_CLIENT_SECRET");
        String redirectUri = System.getenv("STOCKX_REDIRECT_URI");

        // Verify environment variables
        if (apiKey == null || clientId == null ||
                clientSecret == null || redirectUri == null) {

            throw new IllegalStateException(
                    "Missing StockX environment variables."
            );
        }

        // Check whether a valid token already exists
        if (isAuthenticated()) {
            return;
        }

        // Generate OAuth state
        expectedState = UUID.randomUUID().toString();

        // Reset authentication variables
        authorizationCode = null;
        accessToken = null;
        tokenRequestSuccessful = false;
        tokenResponseStatus = 0;

        // Create callback server
        server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/callback", exchange -> {

            try {

                URI requestURI = exchange.getRequestURI();

                String query = requestURI.getRawQuery();

                Map<String, String> parameters =
                        parseQuery(query);

                String returnedState = parameters.get("state");

                String returnedCode = parameters.get("code");

                String error = parameters.get("error");

                // Validate OAuth state
                if (returnedState == null ||
                        !returnedState.equals(expectedState)) {

                    sendBrowserResponse(
                            exchange,
                            "Invalid authorization state. Please try again."
                    );

                    return;
                }

                // Check for authorization errors
                if (error != null) {

                    sendBrowserResponse(
                            exchange,
                            "StockX authorization failed."
                    );

                    return;
                }

                // Check authorization code
                if (returnedCode == null ||
                        returnedCode.isBlank()) {

                    sendBrowserResponse(
                            exchange,
                            "No authorization code received."
                    );

                    return;
                }

                authorizationCode = returnedCode;

                // Exchange authorization code for tokens
                exchangeAuthorizationCode();

                // Respond to browser
                if (tokenRequestSuccessful &&
                        accessToken != null) {

                    sendBrowserResponse(
                            exchange,
                            "SneakTrade successfully authenticated with StockX!"
                    );

                } else {

                    sendBrowserResponse(
                            exchange,
                            "StockX token exchange failed. HTTP Status: "
                                    + tokenResponseStatus
                    );
                }

            } catch (Exception e) {

                tokenRequestSuccessful = false;

                tokenResponseStatus = -1;

                try {

                    sendBrowserResponse(
                            exchange,
                            "An error occurred during StockX authentication."
                    );

                } catch (Exception ignored) {
                    // Browser response could not be sent.
                }

            } finally {

                authenticationLatch.countDown();

            }

        });

        // Start callback server
        server.start();

        try {

            // Open StockX authorization page
            openStockXAuthorization();

            // Wait for authorization to finish
            boolean completed = authenticationLatch.await(
                    180, TimeUnit.SECONDS
            );

            if (!completed) {

                throw new IllegalStateException(
                        "StockX authorization timed out."
                );
            }

            if (!isAuthenticated()) {

                throw new IllegalStateException(
                        "StockX authentication was unsuccessful. HTTP Status: "
                                + tokenResponseStatus
                );
            }

        } finally {

            // Stop callback server
            if (server != null) {

                server.stop(0);

                server = null;
            }
        }
    }

    /**
     * Parses URL query parameters into a decoded key-value map.
     *
     * @param query the raw query string, or {@code null} when absent
     * @return a map containing the decoded parameter names and values
     */
    private static Map<String, String> parseQuery(String query) {

        Map<String, String> parameters = new HashMap<>();

        if (query == null) {
            return parameters;
        }

        for (String parameter : query.split("&")) {

            String[] parts = parameter.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0],
                    StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(
                    parts[1],
                    StandardCharsets.UTF_8)
                    : "";

            parameters.put(key, value);
        }

        return parameters;
    }

    /**
     * Sends a plain-text response to the browser after the OAuth callback.
     *
     * @param exchange the HTTP exchange representing the callback request
     * @param message the message to display in the browser
     * @throws Exception if the response cannot be sent or the exchange cannot be
     *         closed
     */
    private static void sendBrowserResponse(
            com.sun.net.httpserver.HttpExchange exchange,
            String message) throws Exception {

        byte[] responseBytes =
                message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
                200,
                responseBytes.length
        );

        exchange.getResponseBody().write(responseBytes);

        exchange.close();
    }

    /**
     * Opens the StockX authorization page in the system browser.
     *
     * @throws IllegalStateException if the client ID or redirect URI environment
     *         variables are unavailable, or if the desktop browser cannot be
     *         opened
     * @throws Exception if the browser cannot be launched
     */
    public static void openStockXAuthorization() throws Exception {

        String clientId = System.getenv("STOCKX_CLIENT_ID");

        String redirectUri = System.getenv("STOCKX_REDIRECT_URI");

        String authorizationUrl =
                "https://accounts.stockx.com/authorize" +
                        "?response_type=code" +
                        "&client_id=" + URLEncoder.encode(
                        clientId, StandardCharsets.UTF_8) +
                        "&redirect_uri=" + URLEncoder.encode(
                        redirectUri, StandardCharsets.UTF_8) +
                        "&scope=" + URLEncoder.encode(
                        "offline_access openid",
                        StandardCharsets.UTF_8) +
                        "&audience=" + URLEncoder.encode(
                        "gateway.stockx.com",
                        StandardCharsets.UTF_8) +
                        "&state=" + URLEncoder.encode(
                        expectedState,
                        StandardCharsets.UTF_8);

        if (Desktop.isDesktopSupported()) {

            Desktop.getDesktop().browse(
                    URI.create(authorizationUrl)
            );

        } else {

            throw new IllegalStateException(
                    "Could not open browser automatically."
            );
        }
    }

    /**
     * Exchanges the stored authorization code for StockX access and refresh
     * tokens.
     *
     * <p>The method updates the stored token response status, response body,
     * access token, refresh token, and token expiration time.</p>
     *
     * @throws Exception if the token request cannot be sent or the response cannot
     *         be parsed
     */
    public static void exchangeAuthorizationCode() throws Exception {

        String clientId = System.getenv("STOCKX_CLIENT_ID");

        String clientSecret = System.getenv("STOCKX_CLIENT_SECRET");

        String redirectUri = System.getenv("STOCKX_REDIRECT_URI");

        String tokenUrl =
                "https://accounts.stockx.com/oauth/token";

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
                .header(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                )
                .POST(
                        HttpRequest.BodyPublishers.ofString(requestBody)
                )
                .build();

        // Send request
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Store response information
        tokenResponseStatus = response.statusCode();

        tokenResponseBody = response.body();

        tokenRequestSuccessful = tokenResponseStatus == 200;

        if (tokenRequestSuccessful) {

            JsonNode jsonResponse =
                    mapper.readTree(tokenResponseBody);

            // Extract access token
            accessToken = jsonResponse.hasNonNull("access_token")
                    ? jsonResponse.get("access_token").asText()
                    : null;

            // Extract refresh token
            if (jsonResponse.hasNonNull("refresh_token")) {

                refreshToken =
                        jsonResponse.get("refresh_token").asText();
            }

            // Calculate token expiration
            if (jsonResponse.hasNonNull("expires_in")) {

                long expiresIn =
                        jsonResponse.get("expires_in").asLong();

                tokenExpirationTime =
                        System.currentTimeMillis()
                                + (expiresIn * 1000);
            }

            // Verify token extraction
            tokenRequestSuccessful =
                    accessToken != null &&
                            !accessToken.isBlank();
        }
    }

    /**
     * Attempts to obtain a new access token using the stored refresh token.
     *
     * @return {@code true} if StockX returned a new non-blank access token,
     *         otherwise {@code false}
     * @throws Exception if the refresh request cannot be sent or the response
     *         cannot be parsed
     */
    public static synchronized boolean refreshAccessToken()
            throws Exception {

        if (refreshToken == null || refreshToken.isBlank()) {
            return false;
        }

        String clientId = System.getenv("STOCKX_CLIENT_ID");

        String clientSecret = System.getenv("STOCKX_CLIENT_SECRET");

        String tokenUrl =
                "https://accounts.stockx.com/oauth/token";

        String requestBody =
                "grant_type=refresh_token" +
                        "&client_id=" + URLEncoder.encode(
                        clientId, StandardCharsets.UTF_8) +
                        "&client_secret=" + URLEncoder.encode(
                        clientSecret, StandardCharsets.UTF_8) +
                        "&refresh_token=" + URLEncoder.encode(
                        refreshToken, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(tokenUrl))
                .header(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                )
                .POST(
                        HttpRequest.BodyPublishers.ofString(requestBody)
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        tokenResponseStatus = response.statusCode();

        tokenResponseBody = response.body();

        if (tokenResponseStatus == 200) {

            JsonNode jsonResponse =
                    mapper.readTree(tokenResponseBody);

            accessToken = jsonResponse.hasNonNull("access_token")
                    ? jsonResponse.get("access_token").asText()
                    : null;

            if (jsonResponse.hasNonNull("refresh_token")) {

                refreshToken =
                        jsonResponse.get("refresh_token").asText();
            }

            if (jsonResponse.hasNonNull("expires_in")) {

                long expiresIn =
                        jsonResponse.get("expires_in").asLong();

                tokenExpirationTime =
                        System.currentTimeMillis()
                                + (expiresIn * 1000);
            }

            return accessToken != null &&
                    !accessToken.isBlank();
        }

        return false;
    }

    /**
     * Returns a valid StockX access token, refreshing it when necessary.
     *
     * <p>A token is considered expired when it is missing or when its expiration
     * time is within one minute.</p>
     *
     * @return a non-expired access token
     * @throws IllegalStateException if the token cannot be refreshed and
     *         reauthorization is required
     * @throws Exception if the refresh request fails
     */
    public static synchronized String getValidAccessToken()
            throws Exception {

        // Check whether the token is missing or expired
        boolean tokenExpired =
                accessToken == null ||
                        System.currentTimeMillis() >= tokenExpirationTime - 60000;

        if (tokenExpired) {

            boolean refreshed = refreshAccessToken();

            if (!refreshed) {

                throw new IllegalStateException(
                        "Access token expired. Reauthorization is required."
                );
            }
        }

        return accessToken;
    }

    /**
     * Returns the current StockX access token without checking expiration.
     *
     * @return the stored access token, or {@code null} when unavailable
     */
    public static String getAccessToken() {
        return accessToken;
    }

    /**
     * Checks whether the application currently has a valid StockX access token.
     *
     * @return {@code true} if token acquisition succeeded and the token has not
     *         expired, otherwise {@code false}
     */
    public static boolean isAuthenticated() {

        return tokenRequestSuccessful &&
                accessToken != null &&
                !accessToken.isBlank() &&
                System.currentTimeMillis() < tokenExpirationTime - 60000;
    }

    /**
     * Returns whether the most recent token request was successful.
     *
     * @return {@code true} if the latest token request succeeded, otherwise
     *         {@code false}
     */
    public static boolean isTokenRequestSuccessful() {
        return tokenRequestSuccessful;
    }

}




