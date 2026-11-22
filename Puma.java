public class Puma extends Sneaker {

    // Constructor
    public Puma(String model, double size,
                String colorway, String condition) {

        super("Puma", model, size, colorway, condition);
    }

    // Override toString method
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
