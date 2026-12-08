/**
 * Represents an Adidas sneaker, extending the base Sneaker class.
 */
public class Adidas extends Sneaker {

    /**
     * Constructs a new Adidas sneaker with the specified attributes.
     * The brand is automatically set to "Adidas".
     *
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public Adidas(String model, double size,
                  String colorway, String condition) {

        super("Adidas", model, size, colorway, condition);
    }

    /**
     * Returns a string representation of the Adidas sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    @Override
    public String toString() {
        return "Adidas Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

