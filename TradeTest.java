public class TradeTest {

    public static void main(String[] args) {

        // Create two users
        User user1 = new User("Tasmia");
        User user2 = new User("Thai");

        // Create sneakers
        Sneaker nike = new Nike(
                "Air Jordan 1",
                9.0,
                "Chicago",
                "Excellent"
        );

        Sneaker jordan = new Jordan(
                "Jordan 4 Retro",
                10.0,
                "Military Black",
                "Good"
        );

        // Add sneakers to collections
        user1.getCollection().addSneaker(nike);
        user2.getCollection().addSneaker(jordan);

        // Create a trade request
        Trade trade = new Trade(
                user1,
                user2,
                nike,
                jordan
        );

        // Display trade request
        System.out.println("Trade Request:");
        System.out.println(trade);

        // User 2 accepts the trade
        boolean successful = trade.acceptTrade(user2);

        if (successful) {
            System.out.println("\nTrade completed successfully!");
        } else {
            System.out.println("\nTrade could not be completed.");
        }

        // Display updated collections
        System.out.println("\nUser 1 Collection:");
        user1.getCollection().displayCollection();

        System.out.println("\nUser 2 Collection:");
        user2.getCollection().displayCollection();
    }
}