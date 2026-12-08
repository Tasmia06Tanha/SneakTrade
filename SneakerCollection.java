import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages a collection of sneakers for a user.
 * Provides functionality to add, remove, search, and display sneakers.
 */
public class SneakerCollection {

    /** The list of sneakers in the collection */
    private final ArrayList<Sneaker> sneakers;

    /**
     * Constructs a new empty SneakerCollection.
     */
    public SneakerCollection() {
        sneakers = new ArrayList<>();
    }

    /**
     * Adds a sneaker to the collection if it is not null and not already present.
     *
     * @param sneaker the sneaker to add
     * @return true if the sneaker was added, false if it was null or already in the collection
     */
    public boolean addSneaker(Sneaker sneaker) {

        if (sneaker == null || sneakers.contains(sneaker)) {
            return false;
        }

        sneakers.add(sneaker);
        return true;
    }

    /**
     * Removes a sneaker from the collection.
     *
     * @param sneaker the sneaker to remove
     * @return true if the sneaker was removed, false if it was not in the collection
     */
    public boolean removeSneaker(Sneaker sneaker) {
        return sneakers.remove(sneaker);
    }

    /**
     * Checks if a sneaker is in the collection.
     *
     * @param sneaker the sneaker to check for
     * @return true if the sneaker is in the collection, false otherwise
     */
    public boolean containsSneaker(Sneaker sneaker) {
        return sneakers.contains(sneaker);
    }

    /**
     * Returns an unmodifiable copy of all sneakers in the collection.
     *
     * @return an unmodifiable list of sneakers
     */
    public List<Sneaker> getSneakers() {
        return Collections.unmodifiableList(
                new ArrayList<>(sneakers)
        );
    }

    /**
     * Returns the number of sneakers in the collection.
     *
     * @return the size of the collection
     */
    public int getCollectionSize() {
        return sneakers.size();
    }

    /**
     * Displays all sneakers in the collection to the console.
     * Prints a message if the collection is empty.
     */
    public void displayCollection() {

        if (sneakers.isEmpty()) {
            System.out.println("Your collection is empty.");
            return;
        }

        System.out.println("Sneaker Collection");

        for (int i = 0; i < sneakers.size(); i++) {
            System.out.println("\nSneaker " + (i + 1));
            System.out.println(sneakers.get(i));
        }
    }
}
