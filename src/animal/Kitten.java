package animal;

/*
 * Kittens are always FEMALE: the constructor has no sex parameter.
 */
public class Kitten extends Cat {

    public Kitten(String name, int age) {
        super(name, age, Sex.FEMALE);
    }

    @Override
    public String makeSound() {
        return "Mew!";
    }
}
