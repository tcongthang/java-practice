package gsm;

public class Call {
    private String date;
    private String time;
    private String dialedPhoneNumbers;
    private int duration; // in seconds
    public Call(String date, String time, String dialedPhoneNumber, int duration){
        setDate(date);
        setTime(time);
        setDialedPhoneNumbers(dialedPhoneNumber);
        setDuration(duration);
    }
    
    public String getDate() {
        return date;
    }
    public void setDate (String date) {
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Date cannot be null or empty.");
        }
        this.date = date;
    }
    public String getTime() {
        return time;
    }
    public void setTime (String time) {
        if (time == null || time.isBlank()) {
            throw new IllegalArgumentException("Time cannot be null or empty.");
        }
        this.time = time;
    }
    public String getDialedPhoneNumbers() {
        return dialedPhoneNumbers;
    }
    public void setDialedPhoneNumbers (String dialedPhoneNumbers) {
        if (dialedPhoneNumbers == null || dialedPhoneNumbers.isBlank()) {
            throw new IllegalArgumentException("Dialed phone number cannot be null or empty.");
        }
        this.dialedPhoneNumbers = dialedPhoneNumbers;
    }
    public int getDuration() {
        return duration;
    }
    public void setDuration (int duration) {
        if (duration < 0) {
            throw new IllegalArgumentException("Duration cannot be negative.");
        }
        this.duration = duration;
    }


    @Override
    public String toString() {
        return "Call{" +
                "date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", dialedPhoneNumbers='" + dialedPhoneNumbers + '\'' +
                ", duration=" + duration +
                '}';
    }
}
