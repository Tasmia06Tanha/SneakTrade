import java.util.UUID;

/**
 * Represents a trade between two users in the SneakTrade application.
 * Manages the exchange of sneakers between users with validation and status tracking.
 */
public class Trade {

    /** The unique identifier for the trade */
    private final String tradeID;
    /** The user who initiated the trade */
    private final User requestingUser;
    /** The user receiving the trade request */
    private final User receivingUser;

    /** The sneaker being offered by the requesting user */
    private final Sneaker offeredSneaker;
    /** The sneaker being requested from the receiving user */
    private final Sneaker requestedSneaker;

    /** The current status of the trade */
    private TradeStatus status;

    /**
     * Constructs a new Trade between two users.
     * Validates that both users are different, both sneakers are owned by their respective users,
     * and that no sneaker is owned by both users.
     *
     * @param requestingUser the user initiating the trade
     * @param receivingUser the user receiving the trade request
     * @param offeredSneaker the sneaker being offered
     * @param requestedSneaker the sneaker being requested
     * @throws IllegalArgumentException if users are null, same, or don't own the specified sneakers
     */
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

    /**
     * Accepts the trade and exchanges the sneakers between users.
     * Only the receiving user can accept a pending trade.
     * Verifies ownership again before performing the exchange.
     *
     * @param respondingUser the user responding to the trade
     * @return true if the trade was accepted and sneakers exchanged, false otherwise
     */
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

    /**
     * Declines the trade.
     * Only the receiving user can decline a pending trade.
     *
     * @param respondingUser the user responding to the trade
     * @return true if the trade was declined, false otherwise
     */
    public boolean declineTrade(User respondingUser) {

        if (status != TradeStatus.PENDING || respondingUser != receivingUser) {
            return false;
        }

        status = TradeStatus.DECLINED;
        return true;
    }

    /**
     * Returns the unique trade ID.
     *
     * @return the trade ID as a string
     */
    public String getTradeID() {
        return tradeID;
    }

    /**
     * Returns the user who initiated the trade.
     *
     * @return the requesting user
     */
    public User getRequestingUser() {
        return requestingUser;
    }

    /**
     * Returns the user receiving the trade request.
     *
     * @return the receiving user
     */
    public User getReceivingUser() {
        return receivingUser;
    }

    /**
     * Returns the sneaker being offered in the trade.
     *
     * @return the offered sneaker
     */
    public Sneaker getOfferedSneaker() {
        return offeredSneaker;
    }

    /**
     * Returns the sneaker being requested in the trade.
     *
     * @return the requested sneaker
     */
    public Sneaker getRequestedSneaker() {
        return requestedSneaker;
    }

    /**
     * Returns the current status of the trade.
     *
     * @return the trade status
     */
    public TradeStatus getStatus() {
        return status;
    }

    /**
     * Returns a string representation of the trade.
     *
     * @return a formatted string containing trade ID, users, sneakers, and status
     */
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
