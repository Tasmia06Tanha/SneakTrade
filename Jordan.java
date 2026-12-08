/**
 * Represents a Jordan sneaker, extending the base Sneaker class.
 */
public class Jordan extends Sneaker {

    /**
     * Constructs a new Jordan sneaker with the specified attributes.
     * The brand is automatically set to "Jordan".
     *
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public Jordan(String model, double size,
                  String colorway, String condition) {

        super("Jordan", model, size, colorway, condition);
    }

    /**
     * Returns a string representation of the Jordan sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    @Override
    public String toString() {
        return "Jordan Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

