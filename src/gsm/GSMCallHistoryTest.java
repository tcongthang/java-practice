package gsm;

public class GSMCallHistoryTest {
    Call call1 = new Call("2023-10-01", "10:00", "1234567890", 120);
    Call call2 = new Call("2023-10-02", "11:00", "0987654321", 180);
    Call call3 = new Call("2023-10-03", "12:00", "5555555555", 240);
    

    GSMCallHistoryTest() {
        GSM phone = new GSM("Galaxy S21", "Samsung", 799.99, "John Doe", new Battery("Li-ion", 240.0, 12.0, BatteryType.LI_ION), new Display(6.2, 16000000));
        phone.addCallHistory(call1);
        phone.addCallHistory(call2);
        phone.addCallHistory(call3);

        System.out.println("Call History:");
        for (Call call : phone.getCallHistory()) {
            System.out.println(call.toString());
        }

        double pricePerMinute = 0.5;
        double totalPrice = phone.calculateTotalCallPrice(pricePerMinute);
        System.out.println("Total Call Price: $" + totalPrice);

        phone.deleteCallHistory(call2);
        System.out.println("Call History after deleting call2:");
        for (Call call : phone.getCallHistory()) {
            System.out.println(call.toString());
        }

        phone.clearCallHistory();
        System.out.println("Call History after clearing:");
        for (Call call : phone.getCallHistory()) {
            System.out.println(call.toString());
        }
    }
}
