package framework.utils;

/**
 * Turns a price shown on the page, like "$29.99", into a number: 29.99.
 * Utility class: same style as ConfigReader (final, private constructor, static method).
 */
public final class PriceParse {

    // 1. Constructor: block "new PriceParse()" (same reason as ConfigReader)
    private PriceParse() { }

    // 2. The only public method
    public static double parse(String text) {

        // Step 1 - Guard: text is null OR blank -> throw IllegalArgumentException
        //          (check null FIRST, before calling any method on text)
        if (text == null) {
            throw new IllegalArgumentException("invalid text input");
        } else if (text.isBlank()){
            throw new IllegalArgumentException("price should not blank");
        }
        String price = text.trim().replace("$","");
            
        try    { return Double.parseDouble(price) ; }                       // Double.parse______(...)
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price: " + price, e);   // keep the cause
        }

    }
}
