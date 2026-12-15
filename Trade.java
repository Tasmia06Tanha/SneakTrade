import java.util.UUID;

/**
 * Represents a peer-to-peer sneaker trade request between two {@link User}
 * accounts.
 *
 * <p>A trade pairs one sneaker offered by the requesting user with one sneaker
 * requested from the receiving user. The trade remains {@link TradeStatus#PENDING}
 * until the receiving user accepts or declines it. Acceptance transfers the
 * sneakers between the users' {@link SneakerCollection} instances.</p>
 */
public class Trade {

    /** The unique identifier assigned to this trade. */
    private final String tradeID;

    /** The user who created and sent the trade request. */
    private final User requestingUser;

    /** The user who receives and responds to the trade request. */
    private final User receivingUser;

    /** The sneaker offered by the requesting user. */
    private final Sneaker offeredSneaker;

    /** The sneaker requested from the receiving user. */
    private final Sneaker requestedSneaker;

    /** The current lifecycle state of the trade. */
    private TradeStatus status;

    /**
     * Creates a new pending trade request after validating the participants and
     * sneaker ownership.
     *
     * @param requestingUser the user offering a sneaker and creating the request
     * @param receivingUser the user being asked to provide a sneaker in return
     * @param offeredSneaker the sneaker offered by {@code requestingUser}
     * @param requestedSneaker the sneaker requested from {@code receivingUser}
     * @throws IllegalArgumentException if either user or sneaker is {@code null},
     *         if the users are the same, or if either user does not own the
     *         corresponding sneaker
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

        this.tradeID = UUID.randomUUID().toString();
        this.requestingUser = requestingUser;
        this.receivingUser = receivingUser;
        this.offeredSneaker = offeredSneaker;
        this.requestedSneaker = requestedSneaker;
        this.status = TradeStatus.PENDING;
    }

    /**
     * Restores a previously saved trade with its stored identifier, participants,
     * sneakers, and status.
     *
     * <p>This constructor does not perform the ownership validation used when
     * creating a new trade.</p>
     *
     * @param tradeID the persisted trade identifier
     * @param requestingUser the user who created the trade request
     * @param receivingUser the user who receives the trade request
     * @param offeredSneaker the sneaker offered by the requesting user
     * @param requestedSneaker the sneaker requested from the receiving user
     * @param status the persisted {@link TradeStatus} value
     * @throws IllegalArgumentException if any argument is {@code null}
     */
    public Trade(String tradeID,
                 User requestingUser,
                 User receivingUser,
                 Sneaker offeredSneaker,
                 Sneaker requestedSneaker,
                 TradeStatus status) {

        if (tradeID == null || requestingUser == null ||
                receivingUser == null || offeredSneaker == null ||
                requestedSneaker == null || status == null) {

            throw new IllegalArgumentException("Trade information cannot be null.");
        }

        this.tradeID = tradeID;
        this.requestingUser = requestingUser;
        this.receivingUser = receivingUser;
        this.offeredSneaker = offeredSneaker;
        this.requestedSneaker = requestedSneaker;
        this.status = status;
    }

    /**
     * Accepts this trade on behalf of the receiving user and transfers the
     * sneakers between both collections.
     *
     * <p>The trade must still be pending, {@code respondingUser} must be the
     * receiving user, and both sneakers must still be present in their original
     * collections. If ownership cannot be transferred, the method attempts to
     * restore any sneaker that was already removed.</p>
     *
     * @param respondingUser the user responding to the trade request
     * @return {@code true} if the trade was accepted and the sneakers were
     *         exchanged, otherwise {@code false}
     */
    public boolean acceptTrade(User respondingUser) {

        if (status != TradeStatus.PENDING || respondingUser != receivingUser) {
            return false;
        }

        SneakerCollection firstCollection = requestingUser.getCollection();
        SneakerCollection secondCollection = receivingUser.getCollection();

        if (!firstCollection.containsSneaker(offeredSneaker) ||
                !secondCollection.containsSneaker(requestedSneaker)) {
            return false;
        }

        boolean firstRemoved = firstCollection.removeSneaker(offeredSneaker);
        boolean secondRemoved = secondCollection.removeSneaker(requestedSneaker);

        if (!firstRemoved || !secondRemoved) {

            if (firstRemoved) {
                firstCollection.addSneaker(offeredSneaker);
            }

            if (secondRemoved) {
                secondCollection.addSneaker(requestedSneaker);
            }

            return false;
        }

        firstCollection.addSneaker(requestedSneaker);
        secondCollection.addSneaker(offeredSneaker);

        status = TradeStatus.ACCEPTED;

        return true;
    }

    /**
     * Declines this trade on behalf of the receiving user.
     *
     * <p>The trade must still be pending and {@code respondingUser} must be the
     * receiving user. No sneakers are transferred when a trade is declined.</p>
     *
     * @param respondingUser the user responding to the trade request
     * @return {@code true} if the trade was declined, otherwise {@code false}
     */
    public boolean declineTrade(User respondingUser) {

        if (status != TradeStatus.PENDING || respondingUser != receivingUser) {
            return false;
        }

        status = TradeStatus.DECLINED;

        return true;
    }

    /**
     * Returns the unique identifier of this trade.
     *
     * @return the trade identifier
     */
    public String getTradeID() {
        return tradeID;
    }

    /**
     * Returns the user who created this trade request.
     *
     * @return the requesting user
     */
    public User getRequestingUser() {
        return requestingUser;
    }

    /**
     * Returns the user who receives this trade request.
     *
     * @return the receiving user
     */
    public User getReceivingUser() {
        return receivingUser;
    }

    /**
     * Returns the sneaker offered by the requesting user.
     *
     * @return the offered sneaker
     */
    public Sneaker getOfferedSneaker() {
        return offeredSneaker;
    }

    /**
     * Returns the sneaker requested from the receiving user.
     *
     * @return the requested sneaker
     */
    public Sneaker getRequestedSneaker() {
        return requestedSneaker;
    }

    /**
     * Returns the current status of this trade.
     *
     * @return the trade status
     */
    public TradeStatus getStatus() {
        return status;
    }

    /**
     * Returns a formatted description of the trade and its participants.
     *
     * @return a multi-line string containing the trade identifier, users,
     *         sneakers, and status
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
