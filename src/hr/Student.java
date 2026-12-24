package hr;

public class Student extends Human {
    private int grade;

    public Student(String firstname, String lastName, int grade) {
        super(firstname, lastName);
        setGrade(grade);
    }

    public int getGrade() {
        return grade;
    }
    public void setGrade(int grade) {
        if (grade < 1 || grade > 12) {
            throw new IllegalArgumentException("Grade must be between 1 and 12.");
        }
        this.grade = grade;
    }
}
