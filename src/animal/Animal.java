package animal;

/*
 * VERSION WITHOUT INTERFACE.
 * Abstract class: the FAMILY ("is an animal"): shared state (name, age, sex) + shared code.
 * Animal knows NOTHING about makeSound(): each subclass just happens to have a method with that name.
 */
public abstract class Animal implements ISound{
    private String name;
    private int age;
    private Sex sex;

    protected Animal(String name, int age, Sex sex) {
        setName(name);
        setAge(age);
        setSex(sex);
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Sex getSex() {
        return sex;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name;
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative: " + age);
        }
        this.age = age;
    }

    // protected: only subclasses may change sex (Kitten / Tomcat fix it in their constructor)
    protected void setSex(Sex sex) {
        if (sex == null) {
            throw new IllegalArgumentException("Sex cannot be null.");
        }
        this.sex = sex;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{name=" + name + ", age=" + age + ", sex=" + sex + "}";
    }
}
