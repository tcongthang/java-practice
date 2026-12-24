package gsm;

import java.util.ArrayList;

public class GSM {

    private String model;
    private String manufacturer;
    private Double price;
    private String owner;
    private Battery battery;
    private Display display;
    private ArrayList<Call> callHistory = new ArrayList<>();
    static GSM iPhone4S = new GSM("iPhone 4S", "Apple",499.99, "John Doe", new Battery("Li-ion", 240.0, 12.0, BatteryType.LI_ION), new Display(3.5, 16000000));

    public GSM(String model, String manufacturer, Double price, String owner, Battery battery, Display display) {
        setBattery(battery);;
        setDisplay(display);
        setModel(model);
        setManufacturer(manufacturer);
        setPrice(price);
        setOwner(owner);
    }
    public GSM(String model, String manufacturer) {
        setModel(model);
        setManufacturer(manufacturer);
        this.price = null;
        this.owner = null;
        this.battery = null;
        this.display = null;
    }
    
    public static void logGSM(GSM gsm) {
        System.out.println(gsm.toString());
    }

    public ArrayList<Call> addCallHistory(Call call) {
        if (call == null) {
            throw new IllegalArgumentException("Call cannot be null.");
        }
        callHistory.add(call);
        return callHistory;
    }
    public ArrayList<Call> deleteCallHistory(Call call) {
        callHistory.remove(call);
        return callHistory;
    }
    public void clearCallHistory() {
        callHistory.clear();
    }
    public ArrayList<Call> getCallHistory() {
        return callHistory;
    }

    public double calculateTotalCallPrice(double pricePerMinute) {
        double totalPrice = 0.0;
        int totalDuration = 0;
        for (Call call : callHistory){
            totalDuration += call.getDuration();
        }
        totalPrice = (totalDuration / 60.0) * pricePerMinute;
        return totalPrice;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String modelString) {
        if (modelString == null || modelString.isBlank()) {
            throw new IllegalArgumentException("Model cannot be null or empty.");
        }
        this.model = modelString;
    }
    public String getManufacturer() {
        return manufacturer;
    }
    public void setManufacturer(String manufacturerString) {
        if (manufacturerString == null || manufacturerString.isBlank()) {
            throw new IllegalArgumentException("Manufacturer cannot be null or empty.");
        }
        this.manufacturer = manufacturerString;
    }
    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        if (price != null && price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }
    public String getOwner() {
        return owner;
    }
    public void setOwner(String owner) {
        this.owner = owner;
    }
    public Battery getBattery() {
        return battery;
    }
    public void setBattery(Battery battery) {
        this.battery = battery;
    }
    public Display getDisplay() {
        return display;
    }
    public void setDisplay(Display display) {
        this.display = display;
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Model: ").append(model).append("\n");
        sb.append("Manufacturer: ").append(manufacturer).append("\n");
        sb.append("Price: ").append(price).append("\n");
        sb.append("Owner: ").append(owner).append("\n");
        if (battery != null) {
            sb.append("Battery Model: ").append(battery.getModel()).append("\n");
            sb.append("Battery Hours Idle: ").append(battery.getHoursIdle()).append("\n");
            sb.append("Battery Hours Talk: ").append(battery.getHoursTalk()).append("\n");
            sb.append("Battery Type: ").append(battery.getBatteryType()).append("\n");
        }
        if (display != null) {
            sb.append("Display Size: ").append(display.getSize()).append("\n");
            sb.append("Display Number of Colors: ").append(display.getNumberOfColors()).append("\n");
        }
        return sb.toString();
    }
}
