public class Jordan extends Sneaker{

    // Constructor
    public Jordan(String model, double size,
                  String colorway, String condition) {

        super("Jordan", model, size, colorway, condition);
    }

    // Override toString method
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
