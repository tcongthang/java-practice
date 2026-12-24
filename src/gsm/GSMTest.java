package gsm;

import static org.testng.Assert.assertEquals;

public class GSMTest {
    public static void main(String[] args) {
        GSM phone1 = new GSM("Galaxy S21", "Samsung", 799.99, "John Doe", new Battery("Li-ion", 240.0, 12.0, BatteryType.LI_ION), new Display(6.2, 16000000));
        GSM phone2 = new GSM("iPhone 13", "Apple", 999.99, "Jane Smith", new Battery("Li-ion", 300.0, 15.0, BatteryType.LI_ION), new Display(6.1, 16000000));
        GSM phone3 = new GSM("Pixel 6", "Google");
        GSM[] gsms = {phone1, phone2, phone3};
        for (GSM phone : gsms) {
            GSM.logGSM(phone);
        }
        GSM.logGSM(GSM.iPhone4S);


        // hard assertion vs soft=
        assertEquals(phone1.getModel(), "Galaxy S21");
        assertEquals(phone2.getManufacturer(), "Apple");
        assertEquals(phone3.getPrice(), null);
        assertEquals(phone1.getBattery().getModel(), "Li-ion");
    }
}
