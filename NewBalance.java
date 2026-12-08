/**
 * Represents a New Balance sneaker, extending the base Sneaker class.
 */
public class NewBalance extends Sneaker {

    /**
     * Constructs a new New Balance sneaker with the specified attributes.
     * The brand is automatically set to "NewBalance".
     *
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public NewBalance(String model, double size,
                  String colorway, String condition) {

        super("NewBalance", model, size, colorway, condition);
    }

    /**
     * Returns a string representation of the New Balance sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    @Override
    public String toString() {
        return "NewBalance Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

