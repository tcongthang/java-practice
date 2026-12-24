package hr;
import java.util.List;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.Comparator;
public class HRTest {
    public static void main(String[] args){
	List<Student> listStudents = new ArrayList<>();
	listStudents.add(new Student("Minh", "Tran", 7));
	listStudents.add(new Student("An", "Nguyen", 9));
	listStudents.add(new Student("Bao", "Pham", 7));
	listStudents.add(new Student("Linh", "Le", 3));
	listStudents.add(new Student("Khoa", "Vo", 12));
	listStudents.add(new Student("Mai", "Hoang", 5));
	listStudents.add(new Student("Duc", "Dang", 1));
	listStudents.add(new Student("Lan", "Bui", 10));
	listStudents.add(new Student("Huy", "Do", 5));
	listStudents.add(new Student("Thao", "Ngo", 8));
	listStudents.sort(Comparator.comparing(Student::getGrade));
	
    for (Student s : listStudents) {
        System.out.println(s.getFirstName() + " " + s.getLastName() + " - Grade: " + s.getGrade());
    }
	List<Worker> listWorker =  new ArrayList<>();
	listWorker.add(new Worker("Hung", "Nguyen", 500.0, 8));   // 12.5 / giờ
	listWorker.add(new Worker("Tuan", "Le", 800.0, 8));       // 20.0
	listWorker.add(new Worker("Ngoc", "Tran", 300.0, 6));     // 10.0
	listWorker.add(new Worker("Phuc", "Vu", 1000.0, 10));     // 20.0
	listWorker.add(new Worker("Hoa", "Pham", 450.0, 9));      // 10.0
	listWorker.add(new Worker("Long", "Dinh", 1200.0, 8));    // 30.0
	listWorker.add(new Worker("Vy", "Ho", 250.0, 5));         // 10.0
	listWorker.add(new Worker("Quang", "Mai", 600.0, 4));     // 30.0
	listWorker.add(new Worker("Trang", "Ly", 700.0, 7));      // 20.0
	listWorker.add(new Worker("Son", "Cao", 900.0, 12));      // 15.0
	listWorker.sort(Comparator.comparing(Worker::moneyPerHour).reversed());

    for (Worker w : listWorker) {
    System.out.println(w.getFirstName() + " " + w.getLastName() + " - Money per hour: " + w.moneyPerHour());
    }
    List<Human> listHumans = new ArrayList<>();
    listHumans.addAll(listStudents);
    listHumans.addAll(listWorker);
    listHumans.sort(Comparator.comparing(Human::getFirstName).thenComparing(Human::getLastName));
    for (Human h : listHumans) {
        System.out.println(h.getFirstName() + " " + h.getLastName());
    }

    List<String> goodFirstNames = listStudents.stream()
    .filter(s -> s.getGrade() > 7)
    .map(w -> w.getFirstName())
    .toList();

}
}

