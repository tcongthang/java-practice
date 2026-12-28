package animal;

/*
 * A normal cat: any sex. Kitten and Tomcat are special cats (subclasses).
 */
public class Cat extends Animal {

    public Cat(String name, int age, Sex sex) {
        super(name, age, sex);
    }

    @Override
    public String makeSound() {
        return "Meow!";
    }
}
