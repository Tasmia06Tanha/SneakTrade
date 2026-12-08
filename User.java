import java.util.UUID;
import java.util.Base64;
import java.util.List;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Represents a user in the SneakTrade application with full account information.
 * Includes secure password hashing using PBKDF2, user profile details,
 * and a sneaker collection.
 */
public class User {

    /** The unique identifier for the user */
    private final String userID;
    /** The user's first name */
    private String firstName;
    /** The user's last name */
    private String lastName;
    /** The user's username */
    private String username;
    /** The user's email address */
    private String email;
    /** The user's sneaker collection */
    private final SneakerCollection collection;

    /** The salt used for password hashing */
    private String passwordSalt;
    /** The hashed password */
    private String passwordHash;

    /** Number of iterations for PBKDF2 */
    private static final int ITERATIONS = 65536;
    /** Key length in bits for PBKDF2 */
    private static final int KEY_LENGTH = 256;
    /** Salt length in bytes */
    private static final int SALT_LENGTH = 16;

    /**
     * Constructs a new User for registration with full account information.
     * Validates all fields, checks email format, enforces password minimum length,
     * and generates a secure password hash.
     *
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param username the desired username
     * @param email the user's email address
     * @param password the user's password (minimum 8 characters)
     * @throws IllegalArgumentException if any field is blank, email is invalid, or password is too short
     */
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

    /**
     * Constructs a User with only a username for backward compatibility.
     * Used for accounts created before full registration was implemented.
     *
     * @param username the username for the user
     */
    public User(String username) {
        this(UUID.randomUUID().toString(), "", "", username,
                "", "", "");
    }

    /**
     * Constructs a User from saved account data for restoration from JSON.
     * Used when loading previously saved user accounts.
     *
     * @param userID the saved user ID
     * @param firstName the saved first name
     * @param lastName the saved last name
     * @param username the saved username
     * @param email the saved email
     * @param passwordSalt the saved password salt
     * @param passwordHash the saved password hash
     */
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

    /**
     * Checks if a string is null or contains only whitespace.
     *
     * @param value the string to check
     * @return true if the string is blank, false otherwise
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Generates a cryptographically secure random salt for password hashing.
     *
     * @return a Base64-encoded salt string
     */
    private static String generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password using PBKDF2 with HMAC-SHA256.
     *
     * @param password the plaintext password to hash
     * @param salt the Base64-encoded salt
     * @return the Base64-encoded hashed password
     * @throws IllegalStateException if the hashing process fails
     */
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

    /**
     * Verifies a password against the stored hash.
     * Uses constant-time comparison to prevent timing attacks.
     *
     * @param password the password to verify
     * @return true if the password matches, false otherwise
     */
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

    /**
     * Returns the unique user ID.
     *
     * @return the user ID as a string
     */
    public String getUserID() {
        return userID;
    }

    /**
     * Returns the user's first name.
     *
     * @return the first name as a string
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the user's last name.
     *
     * @return the last name as a string
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the username.
     *
     * @return the username as a string
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the email address.
     *
     * @return the email as a string
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the password salt.
     *
     * @return the salt as a Base64-encoded string
     */
    public String getPasswordSalt() {
        return passwordSalt;
    }

    /**
     * Returns the password hash.
     *
     * @return the hash as a Base64-encoded string
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Returns the user's sneaker collection.
     *
     * @return the SneakerCollection object
     */
    public SneakerCollection getCollection() {
        return collection;
    }

    /**
     * Updates the username.
     *
     * @param username the new username
     * @throws IllegalArgumentException if the username is blank
     */
    public void setUsername(String username) {

        if (isBlank(username)) {
            throw new IllegalArgumentException(
                    "Username cannot be empty."
            );
        }

        this.username = username.trim();
    }

    /**
     * Updates the email address.
     *
     * @param email the new email address
     * @throws IllegalArgumentException if the email is blank or invalid
     */
    public void setEmail(String email) {

        if (isBlank(email) || !email.contains("@")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        this.email = email.trim();
    }

    /**
     * Returns a string representation of the user.
     *
     * @return a formatted string containing user ID, name, username, and email
     */
    @Override
    public String toString() {

        return "User ID: " + userID +
                "\nName: " + firstName + " " + lastName +
                "\nUsername: " + username +
                "\nEmail: " + email;
    }
}
