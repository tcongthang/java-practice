package framework.unit;

import framework.utils.PriceParse;
import org.testng.annotations.*;
import static org.testng.Assert.*;

/**
 * UT-02: unit tests for PriceParse.
 * Model: ConfigReaderTest (same package, same style).
 */
public class PriceParserTest {

    // TODO 1 - valid: "$29.99" -> 29.99
    //          assertEquals(actual, expected, 0.001)   // why a delta for double?
    @Test
    public void validPrice(){
        assertEquals(PriceParse.parse("$29.99"), 29.99, 0.001);   // 0.001 = delta (allowed difference)
    }
    // TODO 2 - valid with spaces: " $7.99 " -> 7.99
    @Test
    public void spacePrice(){
        assertEquals(PriceParse.parse(" $29.99 "), 29.99, 0.001);
    }
    @Test
    public void illegalPrice(){
        assertThrows(IllegalArgumentException.class, () -> PriceParse.parse("ab"));
    }
    @Test
    public void nullPrice(){
        assertThrows(IllegalArgumentException.class, () -> PriceParse.parse(null));
    }
    @Test
    public void blankPrice(){
        assertThrows(IllegalArgumentException.class, () -> PriceParse.parse(""));
    }
}
