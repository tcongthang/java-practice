package animal;

/*
 * Tomcats are always MALE: the constructor has no sex parameter.
 */
public class Tomcat extends Cat {

    public Tomcat(String name, int age) {
        super(name, age, Sex.MALE);
    }

    @Override
    public String makeSound() {
        return "MEOOOW!";
    }
}
