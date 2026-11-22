
public class Sneaker {

    // Instance variables
    protected String brand;
    protected  String model;
    protected double size;
    protected String colorway;
    protected String condition;


    // Constructor
    public Sneaker(String brand, String model, double size,
                   String colorway, String condition){
        this.brand = brand;
        this.model = model;
        this.size = size;
        this.colorway = colorway;
        this.condition = condition;

    }



    // Display sneaker information
    public String toString() {
        return "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}

