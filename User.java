import java.util.UUID;
import java.util.Base64;
import java.util.List;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {

    private final String userID;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private final SneakerCollection collection;

    private String passwordSalt;
    private String passwordHash;



    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    // Constructor for registering a new user
    public User(String firstName, String lastName,
                String username, String email, String password) {

        if (isBlank(firstName) || isBlank(lastName) ||
                isBlank(username) || isBlank(email) ||
                isBlank(password)) {
            throw new IllegalArgumentException(
                    "All account fields are required."
            );
        }

        if (!email.contains("@")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters."
            );
        }

        this.userID = UUID.randomUUID().toString();
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.username = username.trim();
        this.email = email.trim();

        this.passwordSalt = generateSalt();
        this.passwordHash = hashPassword(password, passwordSalt);

        this.collection = new SneakerCollection();
    }

    // Constructor for loading older accounts
    public User(String username) {
        this(UUID.randomUUID().toString(), "", "", username,
                "", "", "");
    }

    // Constructor for restoring saved accounts from JSON
    public User(String userID, String firstName, String lastName,
                String username, String email,
                String passwordSalt, String passwordHash) {

        this.userID = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;

        this.collection = new SneakerCollection();
    }

    // Check whether a required field is empty
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Generate a random password salt
    private static String generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Hash a password using PBKDF2
    private static String hashPassword(String password, String salt) {

        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);

            PBEKeySpec specification = new PBEKeySpec(
                    password.toCharArray(),
                    saltBytes,
                    ITERATIONS,
                    KEY_LENGTH
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] hashedPassword =
                        factory.generateSecret(specification).getEncoded();

                return Base64.getEncoder()
                        .encodeToString(hashedPassword);

            } finally {
                specification.clearPassword();
            }

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Unable to process password.",
                    exception
            );
        }
    }

    // Verify a password during login
    public boolean verifyPassword(String password) {

        if (isBlank(password) ||
                isBlank(passwordSalt) ||
                isBlank(passwordHash)) {
            return false;
        }

        String enteredPasswordHash =
                hashPassword(password, passwordSalt);

        byte[] enteredHash =
                Base64.getDecoder().decode(enteredPasswordHash);

        byte[] savedHash =
                Base64.getDecoder().decode(passwordHash);

        return MessageDigest.isEqual(enteredHash, savedHash);
    }

    // Getters
    public String getUserID() {
        return userID;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public SneakerCollection getCollection() {
        return collection;
    }

    // Update username
    public void setUsername(String username) {

        if (isBlank(username)) {
            throw new IllegalArgumentException(
                    "Username cannot be empty."
            );
        }

        this.username = username.trim();
    }

    // Update email
    public void setEmail(String email) {

        if (isBlank(email) || !email.contains("@")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        this.email = email.trim();
    }

    // Display user information
    @Override
    public String toString() {

        return "User ID: " + userID +
                "\nName: " + firstName + " " + lastName +
                "\nUsername: " + username +
                "\nEmail: " + email;
    }
}
