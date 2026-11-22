public class Adidas extends Sneaker {

    // Constructor
    public Adidas(String model, double size,
                  String colorway, String condition) {

        super("Adidas", model, size, colorway, condition);
    }

    // Override toString method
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
