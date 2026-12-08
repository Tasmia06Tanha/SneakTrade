/**
 * Represents a Nike sneaker, extending the base Sneaker class.
 */
public class Nike extends Sneaker {

    /**
     * Constructs a new Nike sneaker with the specified attributes.
     * The brand is automatically set to "Nike".
     *
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public Nike(String model, double size,
                  String colorway, String condition) {

        super("Nike", model, size, colorway, condition);
    }

    /**
     * Returns a string representation of the Nike sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    @Override
    public String toString() {
        return "Nike Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

