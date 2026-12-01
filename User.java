
import java.util.UUID;

public class User {

    private final String userID;
    private String username;
    private final SneakerCollection collection;

    // Constructor
    public User(String username) {
        this.userID = UUID.randomUUID().toString();
        this.username = username;
        this.collection = new SneakerCollection();
    }

    // Getters
    public String getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public SneakerCollection getCollection() {
        return collection;
    }

    // Update username
    public void setUsername(String username) {
        this.username = username;
    }

    // Display user information
    @Override
    public String toString() {
        return "User ID: " + userID +
                "\nUsername: " + username;
    }
}

