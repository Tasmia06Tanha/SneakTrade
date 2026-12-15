/**
 * Represents a sneaker owned by a SneakTrade user.
 *
 * <p>A sneaker contains descriptive catalog information together with user-provided
 * sizing and condition details. Instances are stored in {@link SneakerCollection}
 * objects and referenced by {@link Trade} requests.</p>
 */
public class Sneaker {

    /** The sneaker brand or manufacturer. */
    protected String brand;

    /** The sneaker model or product name. */
    protected String model;

    /** The sneaker size selected by the owner. */
    protected double size;

    /** The sneaker colorway, or {@code null} when unavailable. */
    protected String colorway;

    /** The user-described condition of the sneaker. */
    protected String condition;


    /**
     * Creates a sneaker with the supplied descriptive and ownership details.
     *
     * @param brand the sneaker brand or manufacturer
     * @param model the sneaker model or product name
     * @param size the sneaker size
     * @param colorway the sneaker colorway, or {@code null} when unavailable
     * @param condition the user-described condition of the sneaker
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
     * Returns a formatted description of the sneaker's stored attributes.
     *
     * @return a multi-line string containing the brand, model, size, colorway,
     *         and condition
     */
    @Override
    public String toString() {
        return "Brand: " + brand +
                "\nModel: " + model +
                "\nSize: " + size +
                "\nColorway: " + colorway +
                "\nCondition: " + condition;
    }
}





