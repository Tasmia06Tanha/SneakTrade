# SneakTrade
### Peer-to-Peer Sneaker Trading Platform

## Project Description

SneakTrade is a peer-to-peer sneaker trading platform designed for sneaker enthusiasts who want to exchange sneakers directly with other users.

Unlike traditional sneaker marketplaces, SneakTrade focuses on sneaker-for-sneaker trades rather than buying and selling.

The project consists of two components:

- **Java Application:** Handles user accounts, sneaker collections, StockX API integration, barcode scanning, trade requests, and data persistence.
- **Website Prototype:** Provides a visual interface for users to explore sneakers, manage collections, view profiles, and interact with trade requests.

## Technologies Used

### Java Application
- Java 17
- Maven
- Jackson Databind
- ZXing Core
- ZXing JavaSE
- Java HttpClient
- StockX API
- OAuth 2.0

### Website
- HTML5
- CSS3
- JavaScript
- Browser Local Storage

### Development Tools
- IntelliJ IDEA
- Windsurf
- GitHub

## Project Structure

### Java Source Files

- `Main.java` – Application entry point.
- `SneakTradeApp.java` – Coordinates the main application workflow.
- `Sneaker.java` – Represents sneaker information, including brand, model, size, colorway, and condition.
- `User.java` – Handles user account information and password verification.
- `SneakerCollection.java` – Manages each user's sneaker collection.
- `Trade.java` – Handles trade requests, validation, and sneaker ownership transfers.
- `TradeStatus.java` – Defines trade statuses: PENDING, ACCEPTED, and DECLINED.
- `SneakerAPI.java` – Connects to the StockX catalog API.
- `StockXAuthentication.java` – Handles StockX OAuth authentication.
- `StockXProduct.java` – Represents sneaker information returned by StockX.
- `QRCodeScanner.java` – Processes QR codes and supported barcode images.
- `TradeTest.java` – Provides a manual test of trade functionality.

**Note:** Sneaker brand is represented as an attribute of the `Sneaker` class. Separate brand-specific subclasses are not used in the current implementation.

### Website Files

The website contains the following HTML pages:

- `index.html` – Home page.
- `login.html` – User login.
- `register.html` – Account registration.
- `dashboard.html` – User dashboard.
- `discover.html` – Sneaker discovery.
- `collections.html` – Collection browsing.
- `my-collection.html` – Personal sneaker collection.
- `profile.html` – User profile.
- `trade.html` – Trade management interface.

Additional website resources:

- `assets/css/style.css` – Website styling.
- `data.js` – Sample sneaker catalog and demonstration data.
- `core.js` – Shared website functionality and browser-side application logic.
- `pages.js` – Page rendering and interface functionality.
- `trade.js` – Trade center functionality.

## Java Application Features

### User Accounts
- Create user accounts.
- Log in using a username or email address.
- Password protection using PBKDF2WithHmacSHA256 and randomly generated salts.
- Maintain individual sneaker collections for each account.

### Sneaker Collection Management
- Add sneakers to personal collections.
- Remove sneakers from collections.
- View and manage sneaker information.
- Maintain separate collections for different users.

### StockX API Integration
- Implemented StockX OAuth 2.0 authentication.
- Configured API credentials using environment variables.
- Uses Java HttpClient to communicate with StockX.
- Searches the StockX sneaker catalog.
- Processes JSON responses using Jackson.

### QR Code and Barcode Scanner
- Uses ZXing to process sneaker label images.
- Supports JPEG, JPG, and PNG images.
- Supports QR_CODE, UPC_A, EAN_13, and EAN_8 formats.
- Attempts multiple image orientations.
- Decoded barcode information can be used for StockX catalog searches.

### Trade Management
- Create one-for-one sneaker trade requests.
- Validate sneaker ownership before creating trades.
- Allow receiving users to accept or decline requests.
- Transfer sneaker ownership when a trade is accepted.
- Preserve trade statuses and ownership information.

### Data Persistence
- Uses Jackson for JSON processing.
- Saves user accounts and sneaker collections in `sneaktrade-users.json`.
- Saves trade records in `sneaktrade-trades.json`.
- Reloads saved information when the application starts.

## Website Features

The website prototype provides a visual representation of the SneakTrade platform.

Features include:

- User registration and login interfaces.
- Dashboard navigation.
- Sneaker discovery and catalog filtering.
- Personal sneaker collections.
- User profile pages.
- Incoming and outgoing trade requests.
- Accepting, declining, and managing trade requests.

The website currently uses JavaScript and browser Local Storage to manage its prototype data.

## Project Dependencies

Maven manages the Java application's external dependencies.

Current dependencies include:

- ZXing Core
- ZXing JavaSE
- Jackson Databind

The website does not require Maven dependencies to run independently as a browser-based prototype.

## Setup Instructions

### Java Application

1. Install Java Development Kit 17 or later.
2. Install IntelliJ IDEA.
3. Clone or download the SneakTrade project.
4. Open the project as a Maven project.
5. Allow Maven to download the required dependencies.
6. Configure the StockX environment variables.
7. Run `Main.java` to start the Java application.

### Website

1. Open the SneakTrade project folder in Windsurf or another code editor.
2. Locate `index.html`.
3. Open the website using Live Server or another local development server.
4. Navigate through the website pages.

## StockX Environment Variables

The Java application requires the following environment variables:

- `STOCKX_API_KEY`
- `STOCKX_CLIENT_ID`
- `STOCKX_CLIENT_SECRET`
- `STOCKX_REDIRECT_URI`

## Current Project Limitations

- The Java application currently operates through a console interface.
- The website prototype operates independently from the Java application.
- Website data stored in browser Local Storage is not shared with the Java application's JSON files.
- Local JSON persistence is not a centralized database.
- StockX catalog searches depend on valid API credentials and network availability.
- Barcode scanning does not independently authenticate sneaker authenticity.
- The project does not currently include payment processing, shipping management, or dispute resolution.

## Future Improvements

- Integrate the website with the Java backend.
- Implement centralized database storage.
- Expand barcode and QR-code recognition.
- Improve automated testing.
- Add production-level authentication and account security.
- Improve error handling and application scalability.

## Project Status

SneakTrade is a functional course project prototype consisting of a Java application and a separate website prototype.

The project demonstrates object-oriented Java development, external API integration, OAuth authentication, barcode scanning, JSON persistence, user account management, and peer-to-peer sneaker trading functionality.
