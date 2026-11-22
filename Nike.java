public class Nike extends Sneaker {

    public Nike(String model, double size,
                String colorway, String condition) {

        super("Nike", model, size, colorway, condition);
    }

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
