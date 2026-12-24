package gsm;

public class Battery {
    private String model;
    private BatteryType batteryType;
    private Double hoursIdle;
    private Double hoursTalk; // Double is used instead of double because it can be null, while double cannot be null.
    // 3. Defaults: Double and Integer are null, not 0.
    // Field type	Default if not set
    // Double, Integer, String, Battery (capitalized, class types)	null
    // double, int (lowercase, primitives)	0.0 / 0
    public Battery(String model, Double hoursIdle, Double hoursTalk, BatteryType batteryType) {
        setBatteryType(batteryType);
        setHoursIdle(hoursIdle);
        setHoursTalk(hoursTalk);
        setModel(model);
    }
    public Battery() {
        this.model = null;
        this.hoursIdle = null;
        this.hoursTalk = null;
        this.batteryType = null;
    }
    public Battery(String model) {
        setModel(model);
        this.hoursIdle = null;
        this.hoursTalk = null;
        this.batteryType = null;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public BatteryType getBatteryType() {
        return batteryType;
    }
    public void setBatteryType(BatteryType batteryType) {
        this.batteryType = batteryType;
    }
    public Double getHoursIdle() {
        return hoursIdle;
    }
    public void setHoursIdle(Double hoursIdle) {
        if (hoursIdle != null && hoursIdle < 0) {
            throw new IllegalArgumentException("Hours idle cannot be negative.");
        }
        this.hoursIdle = hoursIdle;
    }
    public Double getHoursTalk() {
        return hoursTalk;
    }
    public void setHoursTalk(Double hoursTalk) {
        if (hoursTalk != null && hoursTalk < 0) {
            throw new IllegalArgumentException("Hours talk cannot be negative.");
        }
        this.hoursTalk = hoursTalk;
    }
    public static void main(String[] args) {
    Battery b1 = new Battery("Li-ion", 240.0, 12.0, BatteryType.LI_ION);
    Battery b2 = new Battery("NiMH", null, null, BatteryType.NI_MH);
    Battery b3 = new Battery();

    System.out.println(b1.model + " " + b1.hoursIdle + " " + b1.hoursTalk + " " + b1.batteryType);
    System.out.println(b2.model + " " + b2.hoursIdle + " " + b2.hoursTalk + " " + b2.batteryType);
    System.out.println(b3.model + " " + b3.hoursIdle + " " + b3.hoursTalk + " " + b3.batteryType);
    }
}
