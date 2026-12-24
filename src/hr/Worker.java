package hr;

public class Worker extends Human{
    private double weekSalary;
    private double workHoursPerDay;
    // public Worker (String firstname, String lastName) {
    //     super(firstname, lastName);
    // }
    public Worker (String firstname, String lastName, double salary, double workHoursPerDay) {
        super(firstname, lastName);
        setWeekSalary(salary);
        setWorkHoursPerDay(workHoursPerDay);
    }

	public void setWeekSalary(double weekSalary) {
		if (weekSalary < 0) {
			throw new IllegalArgumentException("Week salary cannot be negative.");
		}
		this.weekSalary = weekSalary;
	}

	public double getWeekSalary() {
		return this.weekSalary;
	}
    public void setWorkHoursPerDay(double workHoursPerDay) {
        if (workHoursPerDay <= 0 || workHoursPerDay > 20) {
            throw new IllegalArgumentException("Work hours per day cannot be negative or exceed 20.");
        }
        this.workHoursPerDay = workHoursPerDay;
    }

    public double getWorkHoursPerDay() {
        return this.workHoursPerDay;
    }
	public double moneyPerHour(){

	return weekSalary / (workHoursPerDay * 5); // Assuming a 5-day work week
	}
}
