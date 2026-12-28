package animal;

public class Frog extends Animal {

    public Frog(String name, int age, Sex sex) {
        super(name, age, sex);
    }

    @Override
    public String makeSound() {
        return "Ribbit!";
    }
}
