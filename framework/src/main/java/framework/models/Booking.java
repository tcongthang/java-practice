package framework.models;

public class Booking {
    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;
    public Booking() {
    }
    public String getFirstname() {
        return firstname;
    }
    public String getLastname() {
        return lastname;
    }
    public Integer getTotalprice() {
        return totalprice;
    }
    public Boolean getDepositpaid() {
        return depositpaid;
    }
    public BookingDates getBookingdates() {
        return bookingdates;
    }
    public String getAdditionalneeds() {
        return additionalneeds;
    }
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }
    public void setTotalprice(Integer totalprice) {
        this.totalprice = totalprice;
    }
    public void setDepositpaid(Boolean depositpaid) {
        this.depositpaid = depositpaid;
    }
    public void setBookingdates(BookingDates bookingdates) {
        this.bookingdates = bookingdates;
    }
    public void setAdditionalneeds(String additionalneeds) {
        this.additionalneeds = additionalneeds;
    }
    
}
