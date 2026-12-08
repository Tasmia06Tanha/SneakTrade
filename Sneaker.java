/**
 * Represents a sneaker with brand, model, size, colorway, and condition information.
 * This is the base class for all brand-specific sneaker subclasses.
 */
public class Sneaker {

    /** The brand of the sneaker */
    protected String brand;
    /** The model name of the sneaker */
    protected  String model;
    /** The size of the sneaker */
    protected double size;
    /** The colorway of the sneaker */
    protected String colorway;
    /** The condition of the sneaker */
    protected String condition;


    /**
     * Constructs a new Sneaker with the specified attributes.
     *
     * @param brand the brand of the sneaker
     * @param model the model name of the sneaker
     * @param size the size of the sneaker
     * @param colorway the colorway of the sneaker
     * @param condition the condition of the sneaker
     */
    public Sneaker(String brand, String model, double size,
                   String colorway, String condition){
        this.brand = brand;
        this.model = model;
        this.size = size;
        this.colorway = colorway;
        this.condition = condition;

    }



    /**
     * Returns a string representation of the sneaker.
     *
     * @return a formatted string containing the sneaker's brand, model, size, colorway, and condition
     */
    public String toString() {
        return "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}



