package framework.unit;
import org.testng.annotations.*;

public class LifeCycleTest {
    @BeforeSuite
    public void beforeSuite() {
        System.out.println("BeforeSuite");
    }

    @BeforeTest
    public void beforeTest() {
        System.out.println(" BeforeTest");
    }

    @BeforeClass
    public void beforeClass() {
        System.out.println("  BeforeClass - before LifeCycleTest class");
    }

    @BeforeMethod
    public void beforeMethod() {
        System.out.println("   BeforeMethod (Test method) @Test");
    }

    @Test
    public void testA() {
        System.out.println("    Test A");
    }

    @Test
    public void testB() {
        System.out.println("    Test B");
    }

    @AfterMethod
    public void afterMethod() {
        System.out.println("   AfterMethod Test method) @Test");
    }

    @AfterClass
    public void afterClass() {
        System.out.println("  AfterClass");
    }

    @AfterTest
    public void afterTest() {
        System.out.println(" AfterTest Test file");
    }

    @AfterSuite
    public void afterSuite() {
        System.out.println("AfterSuite (many test files - 1 lan chay ");
    }
}
