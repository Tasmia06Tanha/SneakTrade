/**
 * Provides the console-driven SneakTrade application workflow.
 *
 * <p>This class coordinates StockX authentication, user registration and login,
 * sneaker collection management, barcode-assisted catalog lookup, trade request
 * creation, trade responses, and JSON persistence for users and trades. It
 * delegates domain operations to {@link User}, {@link SneakerCollection},
 * {@link Trade}, {@link SneakerAPI}, {@link QRCodeScanner}, and
 * {@link StockXAuthentication}.</p>
 */
public class SneakTradeApp {

    /**
     * Starts the SneakTrade console application.
     *
     * <p>The method authenticates with StockX, loads persisted users and trades,
     * registers or logs in a user, and runs the main menu for collection and
     * trade operations until the user exits.</p>
     *
     * @param args command-line arguments; not used by the application
     * @throws Exception if StockX authentication, API access, input processing,
     *         or JSON persistence fails
     */
    public static void main(String[] args) throws Exception {

        // Step 1: Authenticate with StockX
        StockXAuthentication.startAuthentication();

        // Step 2: Create scanner and API objects
        SneakerAPI sneakerAPI = new SneakerAPI();
        Scanner userInput = new Scanner(System.in);

        // Step 3: Create JSON storage file
        File storageFile = new File("sneaktrade-users.json");
        File tradesFile = new File("sneaktrade-trades.json");

        // Step 4: Load previously saved users
        List<User> users = loadUsers(storageFile);



// Step 5: Registration and account selection
        User currentUser = null;

        while (currentUser == null) {

            System.out.println("\n===== WELCOME TO SNEAKTRADE =====");
            System.out.println("1. Create an Account");
            System.out.println("2. Select an Existing Account");
            System.out.println("3. Exit");

            System.out.print("\nSelect an option: ");
            String accountChoice = userInput.nextLine();

            switch (accountChoice) {

                case "1":

                    currentUser = registerUser(users, storageFile, userInput);

                    break;


                case "2": {

                    if (users.isEmpty()) {
                        System.out.println("No accounts exist yet. Please register.");
                        break;
                    }

                    System.out.println("\n===== SNEAKTRADE LOGIN =====");

                    System.out.print("Enter username or email: ");
                    String login = userInput.nextLine().trim();

                    System.out.print("Enter password: ");
                    String password = userInput.nextLine();

                    User loggedInUser = null;

                    for (User user : users) {

                        boolean matchingAccount =
                                user.getUsername().equalsIgnoreCase(login) ||
                                        user.getEmail().equalsIgnoreCase(login);

                        if (matchingAccount && user.verifyPassword(password)) {
                            loggedInUser = user;
                            break;
                        }
                    }

                    if (loggedInUser != null) {

                        currentUser = loggedInUser;

                        System.out.println("\nLogin successful!");
                        System.out.println("Welcome back, " + currentUser.getFirstName() + "!");

                    } else {

                        System.out.println("\nInvalid username, email, or password.");
                    }

                    break;
                }

                case "3":

                    saveUsers(users, storageFile);
                    userInput.close();
                    return;

                default:

                    System.out.println("Invalid selection. Please try again.");
            }
        }

        // Store trade requests during this program session

        List<Trade> trades = loadTrades(tradesFile, users);



        // Step 6: Display previously saved collection
        System.out.println("\n===== YOUR SAVED COLLECTION =====");
        currentUser.getCollection().displayCollection();

        // Step 7: Main application menu
        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("          SNEAKTRADE");
            System.out.println("================================");
            System.out.println("Welcome, " + currentUser.getUsername() + "!");

            System.out.println("\n1. View My Collection");
            System.out.println("2. Add Sneakers");
            System.out.println("3. Browse Other Users");
            System.out.println("4. Create Trade Request");
            System.out.println("5. View Trade Requests");
            System.out.println("6. Switch Account");
            System.out.println("7. Exit");

            System.out.print("\nSelect an option: ");
            String menuChoice = userInput.nextLine();

            switch (menuChoice) {

                // View personal collection
                case "1":

                    System.out.println("\n===== MY COLLECTION =====");
                    currentUser.getCollection().displayCollection();

                    break;

                // Add sneakers using barcode scanning and StockX
                case "2": {

                    File folder = new File("SneakerQR");
                    File output = new File("QRResults.txt");

                    // Scan barcode images
                    List<QRCodeScanner.ScannedBarcode> scannedBarcodes =
                            QRCodeScanner.scanFolder(folder, output);

                    // Search StockX using each scanned barcode
                    for (QRCodeScanner.ScannedBarcode barcode : scannedBarcodes) {

                        String barcodeNumber = barcode.getBarcodeText();

                        // Extract SKU if QR code contains a sneaker description
                        if (barcodeNumber.startsWith("SKU:")) {
                            barcodeNumber = barcodeNumber.split("\\|")[0]
                                    .replace("SKU:", "")
                                    .trim();
                        }

                        String stockXResult =
                                sneakerAPI.searchSneakers(barcodeNumber);

                        // Convert JSON response into sneaker objects
                        List<StockXProduct> products =
                                sneakerAPI.parseProducts(stockXResult);

                        System.out.println("\nBarcode scanned: " + barcodeNumber);
                        System.out.println("Products returned by StockX: " + products.size());

                        if (products.isEmpty()) {
                            continue;
                        }

                        // Display sneaker information
                        for (StockXProduct product : products) {

                            System.out.println("\n===== SNEAKER IDENTIFICATION =====");

                            System.out.println("Brand: " + product.getBrand());
                            System.out.println("Name: " + product.getTitle());
                            System.out.println("Style ID: " + product.getStyleId());
                            System.out.println("Colorway: " + product.getColorway());
                            System.out.println("Gender: " + product.getGender());
                            System.out.println("Release Date: " + product.getReleaseDate());
                            System.out.println("Retail Price: $" + product.getRetailPrice());

                            // Ask user to confirm sneaker
                            System.out.println("\nAdd this sneaker to your collection?");
                            System.out.println("1. Yes");
                            System.out.println("2. No");

                            String choice = userInput.nextLine();

                            if (choice.equals("1")) {

                                System.out.println("Sneaker approved!");

                                System.out.print("Enter sneaker size: ");
                                double size = Double.parseDouble(userInput.nextLine());

                                System.out.print("Enter sneaker condition: ");
                                String condition = userInput.nextLine();

                                // Create Sneaker object
                                Sneaker sneaker = new Sneaker(
                                        product.getBrand(),
                                        product.getTitle(),
                                        size,
                                        product.getColorway(),
                                        condition
                                );

                                // Add sneaker to selected user's collection
                                boolean added =
                                        currentUser.getCollection().addSneaker(sneaker);

                                if (added) {
                                    System.out.println("\nSneaker successfully added!");
                                } else {
                                    System.out.println("\nSneaker could not be added.");
                                }

                                currentUser.getCollection().displayCollection();

                            } else {
                                System.out.println("Sneaker skipped.");
                            }
                        }
                    }

                    // Save updated collections
                    saveUsers(users, storageFile);

                    System.out.println("\nUser information successfully saved!");

                    break;
                }

                // Browse other users' collections
                case "3":

                    System.out.println("\n===== OTHER USERS =====");

                    for (User user : users) {

                        if (user != currentUser) {

                            System.out.println("\nUsername: " + user.getUsername());

                            user.getCollection().displayCollection();
                        }
                    }

                    break;

                // Create a trade request
                case "4":

                    createTradeRequest(currentUser, users, trades,tradesFile, userInput);

                    break;

                // View and respond to trade requests
                case "5":

                    viewTradeRequests(currentUser, trades, users, storageFile, tradesFile , userInput);

                    break;

                // Switch accounts - require login credentials
                case "6": {

                    System.out.println("\n===== SWITCH ACCOUNT =====");

                    System.out.print("Enter username or email: ");
                    String login = userInput.nextLine().trim();

                    System.out.print("Enter password: ");
                    String password = userInput.nextLine();

                    User newUser = null;

                    for (User user : users) {

                        boolean matchingAccount =
                                user.getUsername().equalsIgnoreCase(login) ||
                                        (user.getEmail() != null &&
                                                user.getEmail().equalsIgnoreCase(login));

                        if (matchingAccount && user.verifyPassword(password)) {
                            newUser = user;
                            break;
                        }
                    }

                    if (newUser != null) {

                        currentUser = newUser;

                        System.out.println("\nAccount switch successful!");
                        System.out.println("Welcome, " + currentUser.getFirstName() + "!");

                        System.out.println("\n===== YOUR SAVED COLLECTION =====");
                        currentUser.getCollection().displayCollection();

                    } else {
                        System.out.println("\nInvalid username, email, or password.");
                        System.out.println("You are still logged in to your current account.");
                    }

                    break;
                }

                // Exit application
                case "7":

                    saveUsers(users, storageFile);

                    System.out.println("\nYour information has been saved.");
                    System.out.println("Thank you for using SneakTrade!");

                    running = false;

                    break;

                default:

                    System.out.println("Invalid selection. Please try again.");
            }
        }

        userInput.close();
    }

    /**
     * Interactively creates and saves a new trade request for the current user.
     *
     * <p>The method prompts for a receiving user, an offered sneaker, and a
     * requested sneaker, then creates a {@link Trade} and persists the updated
     * trade list. Invalid selections and trade validation failures are reported
     * to the user without terminating the application.</p>
     *
     * @param currentUser the logged-in user creating the trade request
     * @param users all loaded user accounts
     * @param trades the session's trade request list
     * @param tradesFile the JSON file used to persist trade requests
     * @param userInput the scanner used to read console selections
     * @throws Exception if the updated trade list cannot be saved
     */
    public static void createTradeRequest(
            User currentUser,
            List<User> users,
            List<Trade> trades,
            File tradesFile,
            Scanner userInput) throws Exception {


        System.out.println("\n===== CREATE TRADE REQUEST =====");

        List<Sneaker> offeredSneakers =
                currentUser.getCollection().getSneakers();

        if (offeredSneakers.isEmpty()) {
            System.out.println("You need sneakers in your collection before trading.");
            return;
        }

        // Display other users
        List<User> otherUsers = new ArrayList<>();

        for (User user : users) {
            if (user != currentUser) {
                otherUsers.add(user);
            }
        }

        if (otherUsers.isEmpty()) {
            System.out.println("There are no other users available.");
            return;
        }

        System.out.println("\n===== AVAILABLE USERS =====");

        for (int i = 0; i < otherUsers.size(); i++) {
            System.out.println((i + 1) + ". " + otherUsers.get(i).getUsername());
        }

        System.out.print("\nSelect the user you want to trade with: ");

        try {
            int userSelection = Integer.parseInt(userInput.nextLine());

            if (userSelection < 1 || userSelection > otherUsers.size()) {
                System.out.println("Invalid user selection.");
                return;
            }

            User receivingUser = otherUsers.get(userSelection - 1);

            List<Sneaker> requestedSneakers =
                    receivingUser.getCollection().getSneakers();

            if (requestedSneakers.isEmpty()) {
                System.out.println("This user's collection is empty.");
                return;
            }

            // Display current user's sneakers
            System.out.println("\n===== YOUR SNEAKERS =====");

            for (int i = 0; i < offeredSneakers.size(); i++) {
                System.out.println("\n" + (i + 1) + ".");
                System.out.println(offeredSneakers.get(i));
            }

            System.out.print("\nSelect the sneaker you want to offer: ");

            int offeredSelection = Integer.parseInt(userInput.nextLine());

            if (offeredSelection < 1 || offeredSelection > offeredSneakers.size()) {
                System.out.println("Invalid sneaker selection.");
                return;
            }

            Sneaker offeredSneaker =
                    offeredSneakers.get(offeredSelection - 1);

            // Display other user's sneakers
            System.out.println("\n===== " + receivingUser.getUsername()
                    + "'S SNEAKERS =====");

            for (int i = 0; i < requestedSneakers.size(); i++) {
                System.out.println("\n" + (i + 1) + ".");
                System.out.println(requestedSneakers.get(i));
            }

            System.out.print("\nSelect the sneaker you want in return: ");

            int requestedSelection = Integer.parseInt(userInput.nextLine());

            if (requestedSelection < 1 ||
                    requestedSelection > requestedSneakers.size()) {

                System.out.println("Invalid sneaker selection.");
                return;
            }

            Sneaker requestedSneaker =
                    requestedSneakers.get(requestedSelection - 1);

            // Create the trade
            Trade trade = new Trade(
                    currentUser,
                    receivingUser,
                    offeredSneaker,
                    requestedSneaker
            );

            trades.add(trade);
            saveTrades(trades, tradesFile);

            System.out.println("\n===== TRADE REQUEST CREATED =====");
            System.out.println(trade);

            System.out.println("\nYour trade request has been sent to "
                    + receivingUser.getUsername() + "!");

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to create trade: " + e.getMessage());
        }
    }

    /**
     * Displays trades involving the current user and allows responses to pending
     * incoming requests.
     *
     * <p>Accepted trades update both users' sneaker collections and are saved
     * with the user data. Declined trades are saved with the trade data.</p>
     *
     * @param currentUser the logged-in user viewing trade requests
     * @param trades the session's trade request list
     * @param users all loaded user accounts
     * @param storageFile the JSON file used to persist user collections
     * @param tradesFile the JSON file used to persist trade requests
     * @param userInput the scanner used to read console selections
     * @throws Exception if user or trade data cannot be saved
     */
    public static void viewTradeRequests(
            User currentUser,
            List<Trade> trades,
            List<User> users,
            File storageFile,
            File tradesFile,
            Scanner userInput) throws Exception {

        System.out.println("\n===== TRADE REQUESTS =====");

        List<Trade> incomingRequests = new ArrayList<>();

        boolean hasRequests = false;

        // Display all trades involving the current user
        for (Trade trade : trades) {

            if (trade.getReceivingUser() == currentUser ||
                    trade.getRequestingUser() == currentUser) {

                hasRequests = true;

                System.out.println("\n----------------------------");
                System.out.println(trade);

                // Only incoming pending requests can be accepted or declined
                if (trade.getReceivingUser() == currentUser &&
                        trade.getStatus() == TradeStatus.PENDING) {

                    incomingRequests.add(trade);
                }
            }
        }

        if (!hasRequests) {
            System.out.println("You do not have any trade requests.");
            return;
        }

        if (incomingRequests.isEmpty()) {
            System.out.println("\nYou have no incoming pending trade requests.");
            return;
        }

        // Display incoming requests that can be answered
        System.out.println("\n===== PENDING REQUESTS =====");

        for (int i = 0; i < incomingRequests.size(); i++) {

            System.out.println("\nRequest " + (i + 1));
            System.out.println(incomingRequests.get(i));
        }

        System.out.print("\nSelect a request to respond to (0 to go back): ");

        try {
            int selection = Integer.parseInt(userInput.nextLine());

            if (selection == 0) {
                return;
            }

            if (selection < 1 || selection > incomingRequests.size()) {
                System.out.println("Invalid request selection.");
                return;
            }

            Trade selectedTrade = incomingRequests.get(selection - 1);

            System.out.println("\n1. Accept Trade");
            System.out.println("2. Decline Trade");

            System.out.print("Choose an action: ");

            String action = userInput.nextLine();

            if (action.equals("1")) {

                boolean accepted = selectedTrade.acceptTrade(currentUser);

                if (accepted) {

                    System.out.println("\nTrade successfully accepted!");

                    // Save updated sneaker collections
                    saveUsers(users, storageFile);
                    saveTrades(trades, tradesFile);

                    System.out.println("Updated collections have been saved.");

                } else {
                    System.out.println("This trade could not be completed.");
                }

            } else if (action.equals("2")) {

                boolean declined = selectedTrade.declineTrade(currentUser);

                if (declined) {
                    saveTrades(trades, tradesFile);
                    System.out.println("\nTrade request declined and saved.");
                } else {
                    System.out.println("Unable to decline this trade.");
                }

            } else {
                System.out.println("Invalid action.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    /**
     * Finds a user account by username without regard to letter case.
     *
     * @param users the user accounts to search
     * @param username the username to locate
     * @return the matching {@link User}, or {@code null} when no account matches
     */
    public static User findUser(List<User> users, String username) {

        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }


    /**
     * Saves user accounts, profile information, credential data, and sneaker
     * collections to a JSON file.
     *
     * @param users the user accounts to persist
     * @param file the destination JSON file
     * @throws Exception if the JSON document cannot be created or written
     */
    public static void saveUsers(List<User> users, File file) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        ObjectNode root = mapper.createObjectNode();
        ArrayNode usersArray = root.putArray("users");

        for (User user : users) {

            ObjectNode userNode = usersArray.addObject();

            userNode.put("userID", user.getUserID());
            userNode.put("firstName", user.getFirstName());
            userNode.put("lastName", user.getLastName());
            userNode.put("username", user.getUsername());
            userNode.put("email", user.getEmail());
            userNode.put("passwordSalt", user.getPasswordSalt());
            userNode.put("passwordHash", user.getPasswordHash());

            ArrayNode sneakersArray = userNode.putArray("sneakers");

            for (Sneaker sneaker : user.getCollection().getSneakers()) {

                ObjectNode sneakerNode = sneakersArray.addObject();

                sneakerNode.put("brand", sneaker.brand);
                sneakerNode.put("model", sneaker.model);
                sneakerNode.put("size", sneaker.size);

                if (sneaker.colorway == null ||
                        sneaker.colorway.equalsIgnoreCase("null")) {

                    sneakerNode.putNull("colorway");

                } else {
                    sneakerNode.put("colorway", sneaker.colorway);
                }

                sneakerNode.put("condition", sneaker.condition);
            }
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
    }

    /**
     * Loads user accounts, profile information, credential data, and sneaker
     * collections from a JSON file.
     *
     * <p>Accounts without saved registration data are restored through the legacy
     * username-only constructor.</p>
     *
     * @param file the JSON file containing saved user data
     * @return the loaded user accounts, or an empty list when the file does not
     *         exist
     * @throws Exception if the file cannot be read or parsed as JSON
     */
    public static List<User> loadUsers(File file) throws Exception {

        List<User> users = new ArrayList<>();

        if (!file.exists()) {
            return users;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(file);

        JsonNode usersArray = root.path("users");

        for (JsonNode userNode : usersArray) {

            String userID = userNode.path("userID").asText("");
            String firstName = userNode.path("firstName").asText("");
            String lastName = userNode.path("lastName").asText("");
            String username = userNode.path("username").asText("");
            String email = userNode.path("email").asText("");
            String passwordSalt = userNode.path("passwordSalt").asText("");
            String passwordHash = userNode.path("passwordHash").asText("");

            User user;

            // Restore accounts with saved account information
            if (!userID.isEmpty()) {

                user = new User(
                        userID,
                        firstName,
                        lastName,
                        username,
                        email,
                        passwordSalt,
                        passwordHash
                );

            } else {

                // Support older accounts created before registration
                user = new User(username);
            }

            JsonNode sneakersArray = userNode.path("sneakers");

            for (JsonNode sneakerNode : sneakersArray) {

                String brand = sneakerNode.path("brand").asText();
                String model = sneakerNode.path("model").asText();
                double size = sneakerNode.path("size").asDouble();

                JsonNode colorwayNode = sneakerNode.path("colorway");

                String colorway = colorwayNode.isNull()
                        ? null
                        : colorwayNode.asText();

                String condition = sneakerNode.path("condition").asText();

                Sneaker sneaker = new Sneaker(
                        brand,
                        model,
                        size,
                        colorway,
                        condition
                );

                user.getCollection().addSneaker(sneaker);
            }

            users.add(user);
        }

        return users;
    }

    /**
     * Loads previously saved trade requests and resolves their users and sneakers.
     *
     * <p>Trades are skipped when either user cannot be found or when either
     * sneaker cannot be located in the appropriate collection. For accepted
     * trades, sneaker ownership is resolved from the post-trade collections.</p>
     *
     * @param file the JSON file containing saved trade data
     * @param users the loaded user accounts used to resolve trade participants
     * @return the restored trade requests, or an empty list when the file does
     *         not exist
     * @throws Exception if the file cannot be read or parsed as JSON, or if a
     *         stored trade status is invalid
     */
    public static List<Trade> loadTrades(File file, List<User> users) throws Exception {

        List<Trade> trades = new ArrayList<>();

        if (!file.exists()) {
            return trades;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(file);

        JsonNode tradesArray = root.path("trades");

        for (JsonNode tradeNode : tradesArray) {

            String tradeID = tradeNode.path("tradeID").asText();

            User requestingUser = findUser(
                    users, tradeNode.path("requestingUsername").asText());

            User receivingUser = findUser(
                    users, tradeNode.path("receivingUsername").asText());

            if (requestingUser == null || receivingUser == null) {
                continue;
            }

            TradeStatus status = TradeStatus.valueOf(
                    tradeNode.path("status").asText());

            Sneaker offeredSneaker;
            Sneaker requestedSneaker;

            if (status == TradeStatus.ACCEPTED) {

                offeredSneaker = findSneaker(
                        receivingUser.getCollection(),
                        tradeNode.path("offeredSneaker"));

                requestedSneaker = findSneaker(
                        requestingUser.getCollection(),
                        tradeNode.path("requestedSneaker"));

            } else {

                offeredSneaker = findSneaker(
                        requestingUser.getCollection(),
                        tradeNode.path("offeredSneaker"));

                requestedSneaker = findSneaker(
                        receivingUser.getCollection(),
                        tradeNode.path("requestedSneaker"));
            }

            if (offeredSneaker == null || requestedSneaker == null) {
                continue;
            }

            Trade trade = new Trade(
                    tradeID,
                    requestingUser,
                    receivingUser,
                    offeredSneaker,
                    requestedSneaker,
                    status);

            trades.add(trade);
        }

        return trades;
    }


    /**
     * Finds a sneaker in a collection using its saved JSON attributes.
     *
     * @param collection the collection to search
     * @param sneakerNode the JSON node containing sneaker attributes
     * @return the matching {@link Sneaker}, or {@code null} when no sneaker
     *         matches all saved attributes
     */
    private static Sneaker findSneaker(
            SneakerCollection collection,
            JsonNode sneakerNode) {

        String brand = sneakerNode.path("brand").asText();
        String model = sneakerNode.path("model").asText();
        double size = sneakerNode.path("size").asDouble();

        JsonNode colorwayNode = sneakerNode.path("colorway");

        String colorway = colorwayNode.isNull()
                ? null
                : colorwayNode.asText();

        String condition = sneakerNode.path("condition").asText();

        for (Sneaker sneaker : collection.getSneakers()) {

            if (java.util.Objects.equals(sneaker.brand, brand) &&
                    java.util.Objects.equals(sneaker.model, model) &&
                    Double.compare(sneaker.size, size) == 0 &&
                    java.util.Objects.equals(sneaker.colorway, colorway) &&
                    java.util.Objects.equals(sneaker.condition, condition)) {

                return sneaker;
            }
        }

        return null;
    }
    /**
     * Saves trade requests, participants, statuses, and sneaker details to a
     * JSON file.
     *
     * @param trades the trade requests to persist
     * @param file the destination JSON file
     * @throws Exception if the JSON document cannot be created or written
     */
    public static void saveTrades(List<Trade> trades, File file) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        ObjectNode root = mapper.createObjectNode();
        ArrayNode tradesArray = root.putArray("trades");

        for (Trade trade : trades) {

            ObjectNode tradeNode = tradesArray.addObject();

            tradeNode.put("tradeID", trade.getTradeID());
            tradeNode.put("requestingUsername",
                    trade.getRequestingUser().getUsername());
            tradeNode.put("receivingUsername",
                    trade.getReceivingUser().getUsername());
            tradeNode.put("status", trade.getStatus().name());

            // Save offered sneaker
            Sneaker offered = trade.getOfferedSneaker();

            ObjectNode offeredNode = tradeNode.putObject("offeredSneaker");

            offeredNode.put("brand", offered.brand);
            offeredNode.put("model", offered.model);
            offeredNode.put("size", offered.size);
            offeredNode.put("condition", offered.condition);

            if (offered.colorway == null) {
                offeredNode.putNull("colorway");
            } else {
                offeredNode.put("colorway", offered.colorway);
            }

            // Save requested sneaker
            Sneaker requested = trade.getRequestedSneaker();

            ObjectNode requestedNode = tradeNode.putObject("requestedSneaker");

            requestedNode.put("brand", requested.brand);
            requestedNode.put("model", requested.model);
            requestedNode.put("size", requested.size);
            requestedNode.put("condition", requested.condition);

            if (requested.colorway == null) {
                requestedNode.putNull("colorway");
            } else {
                requestedNode.put("colorway", requested.colorway);
            }
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
    }
    /**
     * Interactively registers a new user account and saves it to JSON storage.
     *
     * <p>The method prompts for profile and credential information, rejects
     * duplicate usernames or email addresses, creates a {@link User}, persists
     * the updated user list, and returns the new account. Registration failures
     * caused by invalid account data are reported to the user.</p>
     *
     * @param users the existing user accounts
     * @param storageFile the JSON file used to persist user accounts
     * @param userInput the scanner used to read registration input
     * @return the newly created {@link User}, or {@code null} when registration
     *         fails
     * @throws Exception if the updated user list cannot be saved
     */
    public static User registerUser(List<User> users, File storageFile,
                                    Scanner userInput) throws Exception {

        System.out.println("\n===== CREATE ACCOUNT =====");

        System.out.print("Enter first name: ");
        String firstName = userInput.nextLine();

        System.out.print("Enter last name: ");
        String lastName = userInput.nextLine();

        System.out.print("Create a username: ");
        String username = userInput.nextLine();

        System.out.print("Enter email address: ");
        String email = userInput.nextLine();

        System.out.print("Create a password (minimum 8 characters): ");
        String password = userInput.nextLine();

        // Check for an existing username or email
        for (User user : users) {

            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                System.out.println("That username is already taken.");
                return null;
            }

            if (user.getEmail() != null &&
                    user.getEmail().equalsIgnoreCase(email.trim())) {
                System.out.println("That email is already registered.");
                return null;
            }
        }

        try {

            User newUser = new User(
                    firstName,
                    lastName,
                    username,
                    email,
                    password
            );

            users.add(newUser);

            saveUsers(users, storageFile);

            System.out.println("\nYour SneakTrade account was created successfully!");

            return newUser;

        } catch (IllegalArgumentException e) {

            System.out.println("\nRegistration failed: " + e.getMessage());

            return null;
        }
    }
}

        
           
      
