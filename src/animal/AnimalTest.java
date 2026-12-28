package animal;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * VERSION WITHOUT INTERFACE: read the PAIN in soundOf().
 */
public class AnimalTest {

    public static void main(String[] args) {
        Animal[] animals = {
            new Dog("Rex", 5, Sex.MALE),
            new Dog("Bella", 3, Sex.FEMALE),
            new Frog("Kermit", 2, Sex.MALE),
            new Cat("Tom", 4, Sex.MALE),
            new Kitten("Kitty", 1),
            new Kitten("Mimi", 2),
            new Tomcat("Garfield", 6)
        };

        System.out.println("== Each animal makes its own sound");
        for (Animal a : animals) {
            // a.makeSound();   // COMPILE ERROR: cannot find symbol makeSound() in Animal
            System.out.println(a + " says " + soundOf(a));
        }

        System.out.println("\n== Average age per kind (static method)");
        averageAgeByKind(List.of(animals))
            .forEach((kind, avg) -> System.out.printf("%-7s %.2f%n", kind, avg));
    }

    /*
     * THE PAIN: Java does not know every Animal has makeSound(),
     * so we must check the real class one by one and cast (downcasting).
     * - Add a new animal (Bird)? You MUST remember to add one more "if" here.
     * - Forget it? It still compiles; you only see "???" at runtime.
     * - Kitten/Tomcat are caught by "instanceof Cat" and still print their own sound
     *   because Kitten/Tomcat override Cat.makeSound().
     */
    static String soundOf(Animal a) {
        if (a instanceof Dog) {
            return ((Dog) a).makeSound();
        } else if (a instanceof Frog) {
            return ((Frog) a).makeSound();
        } else if (a instanceof Cat) {
            return ((Cat) a).makeSound();
        }
        return "???";
    }

    public static Map<String, Double> averageAgeByKind(List<Animal> animals) {
        return animals.stream()
            .collect(Collectors.groupingBy(
                a -> a.getClass().getSimpleName(),
                TreeMap::new,
                Collectors.averagingInt(Animal::getAge)));
    }
}
