package gsm;

public class Display {
    private Double size;
    private Integer numberOfColors;

    public Display(Double size, Integer numberOfColors) {
        setSize(size);
        setNumberOfColors(numberOfColors);
    }
    public Display(Integer numberOfColors) {
        setNumberOfColors(numberOfColors);
        this.size = null;
    }
    
    public Display(Double size) {
        setSize(size);
    }
    
    public Double getSize() {
        return size;
    }
    
    public void setSize(Double size) {
        if (size != null && size < 0) {
            throw new IllegalArgumentException("Size cannot be negative.");
        }
        this.size = size;
    }
    
    public Integer getNumberOfColors() {
        return numberOfColors;
    }
    
    public void setNumberOfColors(Integer numberOfColors) {
        if (numberOfColors != null && numberOfColors < 0) {
            throw new IllegalArgumentException("Number of colors cannot be negative.");
        }
        this.numberOfColors = numberOfColors;
    }
    
    public static void main(String[] args) {
        Display d1 = new Display(5.5, 16000000);
        Display d2 = new Display(16000000);
        Display d3 = new Display(5000);

        System.out.println(d1.size + " " + d1.numberOfColors);
        System.out.println(d2.size + " " + d2.numberOfColors);
        System.out.println(d3.size + " " + d3.numberOfColors);
    }
}
