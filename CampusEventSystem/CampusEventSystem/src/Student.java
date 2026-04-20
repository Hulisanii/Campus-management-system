public class Student extends User {
    public Student(String userId, String name) {
        super(userId, name, "Student");
    }
    @Override
    public void displayMenu() {
        System.out.println("        STUDENT MENU              ");
        System.out.println("");
        System.out.println("1. View Available Events");
        System.out.println("2. Register for an Event");
        System.out.println("3. Cancel My Registration");
        System.out.println("4. View My Registration Status");
        System.out.println("5. Search Events");
        System.out.println("0. Exit");
        System.out.println("");
        System.out.println("Enter choice: ");
    }
}