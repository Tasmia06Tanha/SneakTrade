import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the collection of sneakers owned by a {@link User}.
 *
 * <p>This class provides controlled access to an internal list of {@link Sneaker}
 * objects. It is used by user profiles and by {@link Trade} when validating and
 * transferring ownership during an accepted trade.</p>
 */
public class SneakerCollection {

    /** The sneakers currently stored in this collection. */
    private final ArrayList<Sneaker> sneakers;

    /**
     * Creates an empty sneaker collection.
     */
    public SneakerCollection() {
        sneakers = new ArrayList<>();
    }

    /**
     * Adds a sneaker to the collection when it is not already present.
     *
     * @param sneaker the sneaker to add
     * @return {@code true} if the sneaker was added, or {@code false} if the
     *         sneaker is {@code null} or already exists in the collection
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
     * @return {@code true} if the sneaker was present and removed, otherwise
     *         {@code false}
     */
    public boolean removeSneaker(Sneaker sneaker) {
        return sneakers.remove(sneaker);
    }

    /**
     * Checks whether a sneaker is present in the collection.
     *
     * @param sneaker the sneaker to locate
     * @return {@code true} if the collection contains the sneaker, otherwise
     *         {@code false}
     */
    public boolean containsSneaker(Sneaker sneaker) {
        return sneakers.contains(sneaker);
    }

    /**
     * Returns an unmodifiable copy of the sneakers in this collection.
     *
     * @return a list containing the collection's sneakers
     */
    public List<Sneaker> getSneakers() {
        return Collections.unmodifiableList(
                new ArrayList<>(sneakers)
        );
    }

    /**
     * Returns the number of sneakers in the collection.
     *
     * @return the collection size
     */
    public int getCollectionSize() {
        return sneakers.size();
    }

    /**
     * Prints the collection's sneakers to standard output.
     *
     * <p>If the collection is empty, an empty-collection message is printed
     * instead.</p>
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
