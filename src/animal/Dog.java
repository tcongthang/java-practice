package animal;

public class Dog extends Animal {

    public Dog(String name, int age, Sex sex) {
        super(name, age, sex);
    }

    @Override
    public String makeSound() {
        return "Woof!";
    }
}
