package framework.models;

public class BookingDates {
    private String checkin;
    private String checkout;
    public BookingDates(){

    }
    
    public BookingDates(String checkin, String checkout){
        setCheckin(checkin);
        setCheckout(checkout);
    }
    public String getCheckin(){
        return checkin;
    }
    public String getCheckout(){
        return checkout;
    }
    public void setCheckin(String checkin){
        this.checkin = checkin;
    }
    public void setCheckout(String checkout){
        this.checkout = checkout;
    }
}
