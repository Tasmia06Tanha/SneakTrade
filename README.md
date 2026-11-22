# SneakTrade

## Project Description
SneakTrade is a peer-to-peer sneaker trading platform. Users will be able to manage their sneaker collections, browse sneakers, and exchange trade requests with other users.

The platform focuses on sneaker-to-sneaker trades rather than buying and selling.

## Technologies Used
- Java
- Maven
- ZXing (QR code and barcode scanning)
- Jackson (JSON processing)
- StockX API
- IntelliJ IDEA

## Current Features and Progress

### Sneaker Classes
Created a parent `Sneaker` class and individual brand classes:
- Nike
- Jordan
- Adidas
- New Balance
- Puma

### StockX API Integration
- Configured StockX API credentials using environment variables.
- Implemented OAuth authentication.
- Successfully tested sneaker catalog searches.
- Retrieved sneaker information including product name, brand, style ID, release date, and retail price.

### QR Code and Barcode Scanner
- Implemented image scanning using ZXing.
- Supports JPEG, JPG, and PNG images.
- Successfully tested QR codes and UPC-A barcodes.
- Some Data Matrix labels still need additional testing.

## Project Dependencies
Maven manages the project's external libraries.

Dependencies include:
- ZXing Core
- ZXing JavaSE
- Jackson Databind

## Setup Instructions

1. Install a compatible Java Development Kit.
2. Install IntelliJ IDEA.
3. Open the project as a Maven project.
4. Allow Maven to download the dependencies.
5. Configure your own StockX credentials using environment variables.

Required environment variables:
- `STOCKX_API_KEY`
- `STOCKX_CLIENT_ID`
- `STOCKX_CLIENT_SECRET`
- `STOCKX_REDIRECT_URI`

**Important:** Never upload API keys, client secrets, access tokens, or refresh tokens to GitHub.

## Upcoming Development
- Convert StockX JSON responses into Java objects.
- Connect barcode scanning to StockX sneaker searches.
- Add sneakers to user collections.
- Develop trade request functionality.
- Build the website interface.

## Project Status
SneakTrade is currently under development.