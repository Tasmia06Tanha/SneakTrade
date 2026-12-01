import java.util.UUID;

public class Trade {

    private final String tradeID;
    private final User requestingUser;
    private final User receivingUser;

    private final Sneaker offeredSneaker;
    private final Sneaker requestedSneaker;

    private TradeStatus status;

    // Constructor
    public Trade(User requestingUser,
                 User receivingUser,
                 Sneaker offeredSneaker,
                 Sneaker requestedSneaker) {

        if (requestingUser == null || receivingUser == null) {
            throw new IllegalArgumentException("Users cannot be null.");
        }

        if (requestingUser == receivingUser) {
            throw new IllegalArgumentException("You cannot trade with yourself.");
        }

        if (offeredSneaker == null || requestedSneaker == null) {
            throw new IllegalArgumentException("Sneakers cannot be null.");
        }

        if (!requestingUser.getCollection().containsSneaker(offeredSneaker)) {
            throw new IllegalArgumentException("You do not own the offered sneaker.");
        }

        if (!receivingUser.getCollection().containsSneaker(requestedSneaker)) {
            throw new IllegalArgumentException("The other user does not own the requested sneaker.");
        }

        if (receivingUser.getCollection().containsSneaker(offeredSneaker) ||
                requestingUser.getCollection().containsSneaker(requestedSneaker)) {
            throw new IllegalArgumentException("A sneaker cannot be owned by both users.");
        }

        this.tradeID = UUID.randomUUID().toString();
        this.requestingUser = requestingUser;
        this.receivingUser = receivingUser;
        this.offeredSneaker = offeredSneaker;
        this.requestedSneaker = requestedSneaker;
        this.status = TradeStatus.PENDING;
    }

    // Accept trade
    public boolean acceptTrade(User respondingUser) {

        if (status != TradeStatus.PENDING || respondingUser != receivingUser) {
            return false;
        }

        SneakerCollection firstCollection = requestingUser.getCollection();
        SneakerCollection secondCollection = receivingUser.getCollection();

        // Check ownership again before exchanging
        if (!firstCollection.containsSneaker(offeredSneaker) ||
                !secondCollection.containsSneaker(requestedSneaker)) {
            return false;
        }

        // Remove sneakers from their original owners
        boolean firstRemoved = firstCollection.removeSneaker(offeredSneaker);
        boolean secondRemoved = secondCollection.removeSneaker(requestedSneaker);

        if (!firstRemoved || !secondRemoved) {

            // Restore original collections if removal fails
            if (firstRemoved) {
                firstCollection.addSneaker(offeredSneaker);
            }

            if (secondRemoved) {
                secondCollection.addSneaker(requestedSneaker);
            }

            return false;
        }

        // Exchange sneakers
        firstCollection.addSneaker(requestedSneaker);
        secondCollection.addSneaker(offeredSneaker);

        status = TradeStatus.ACCEPTED;

        return true;
    }

    // Decline trade
    public boolean declineTrade(User respondingUser) {

        if (status != TradeStatus.PENDING || respondingUser != receivingUser) {
            return false;
        }

        status = TradeStatus.DECLINED;
        return true;
    }

    // Getters
    public String getTradeID() {
        return tradeID;
    }

    public User getRequestingUser() {
        return requestingUser;
    }

    public User getReceivingUser() {
        return receivingUser;
    }

    public Sneaker getOfferedSneaker() {
        return offeredSneaker;
    }

    public Sneaker getRequestedSneaker() {
        return requestedSneaker;
    }

    public TradeStatus getStatus() {
        return status;
    }

    // Display trade information
    @Override
    public String toString() {
        return "Trade ID: " + tradeID +
                "\nFrom: " + requestingUser.getUsername() +
                "\nTo: " + receivingUser.getUsername() +
                "\nOffered Sneaker:\n" + offeredSneaker +
                "\nRequested Sneaker:\n" + requestedSneaker +
                "\nStatus: " + status;
    }
}