/**
 * Represents a Puma sneaker, extending the base Sneaker class.
 */
public class Puma extends Sneaker {

    /**
     * Constructs a new Puma sneaker with the specified attributes.
     * The brand is automatically set to "Puma".
     *
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public Puma(String model, double size,
                  String colorway, String condition) {

        super("Puma", model, size, colorway, condition);
    }

    /**
     * Returns a string representation of the Puma sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    @Override
    public String toString() {
        return "Puma Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

