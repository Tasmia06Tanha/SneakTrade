import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SneakerCollection {

    private final ArrayList<Sneaker> sneakers;

    // Constructor
    public SneakerCollection() {
        sneakers = new ArrayList<>();
    }

    // Add sneaker
    public boolean addSneaker(Sneaker sneaker) {

        if (sneaker == null || sneakers.contains(sneaker)) {
            return false;
        }

        sneakers.add(sneaker);
        return true;
    }

    // Remove sneaker
    public boolean removeSneaker(Sneaker sneaker) {
        return sneakers.remove(sneaker);
    }

    // Check if sneaker exists
    public boolean containsSneaker(Sneaker sneaker) {
        return sneakers.contains(sneaker);
    }

    // Get all sneakers
    public List<Sneaker> getSneakers() {
        return Collections.unmodifiableList(
                new ArrayList<>(sneakers)
        );
    }

    // Get collection size
    public int getCollectionSize() {
        return sneakers.size();
    }

    // Display collection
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