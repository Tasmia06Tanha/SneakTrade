public class NewBalance extends Sneaker {

    // Constructor
    public NewBalance(String model, double size,
                      String colorway, String condition) {

        super("New Balance", model, size, colorway, condition);
    }

    // Override toString method
    @Override
    public String toString() {
        return "New Balance Sneaker\n" +
                "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}
