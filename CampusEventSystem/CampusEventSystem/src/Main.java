import java.util.ArrayList;
import java.util.Scanner;
public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        printBanner();

        System.out.println("      Loading saved data...");
        ArrayList<Event> events = FileHandler.loadAll();
        System.out.println("       " + events.size() + " event(s) loaded.");
        System.out.println();


        EventManager       eventManager       = new EventManager(events, scanner);
        RegistrationManager registrationManager = new RegistrationManager(events, eventManager, scanner);

        // Select role and enter on the main menu  
        boolean running = true;
        while (running) {
            System.out.println("");
            System.out.println("  Select Your Role");
            System.out.println("");
            System.out.println("  1. Staff");
            System.out.println("  2. Student");
            System.out.println("  0. Exit System");
            System.out.println("");
            System.out.println("  Enter choice: ");

            String roleChoice = scanner.nextLine().trim();

            switch (roleChoice) {
                case "1":
                    Staff staff = createStaffSession(scanner);
                    System.out.println("\n  Welcome, " + staff.getName() + "! (Staff)");
                    runStaffMenu(staff, eventManager, scanner);
                    break;

                case "2":
                    Student student = createStudentSession(scanner);
                    System.out.println("\n  Welcome, " + student.getName() + "! (Student)");
                    runStudentMenu(student, eventManager, registrationManager, scanner);
                    break;

                case "0":
                    running = false;
                    System.out.println("\n  Goodbye! All data has been saved.");
                    break;

                default:
                    System.out.println("  ✗ Invalid choice. Please enter 1, 2, or 0.\n");
            }
        }

        scanner.close();
    }
  //Staff menu loop 
    private static void runStaffMenu(Staff staff,
                                     EventManager eventManager,
                                     Scanner scanner) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println();
            staff.displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": eventManager.createEvent();     break;
                case "2": eventManager.updateEvent();     break;
                case "3": eventManager.cancelEvent();     break;
                case "4": eventManager.viewAllEvents();   break;
                case "5": eventManager.viewParticipants();break;
                case "6": eventManager.sortEvents();      break;
                case "7": eventManager.searchEvents();    break;
                case "0":
                    inMenu = false;
                    System.out.println("  Logged out. Returning to role selection.");
                    break;
                default:
                    System.out.println("  ✗ Invalid option. Please try again.");
            }
        }
    }

   //Student menu loop
    private static void runStudentMenu(Student student,
                                       EventManager eventManager,
                                       RegistrationManager regManager,
                                       Scanner scanner) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println();
            student.displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": regManager.viewAvailableEvents();               break;
                case "2": regManager.registerForEvent(student.getUserId()); break;
                case "3": regManager.cancelRegistration(student.getUserId()); break;
                case "4": regManager.viewMyStatus(student.getUserId());   break;
                case "5": eventManager.searchEvents();                    break;
                case "0":
                    inMenu = false;
                    System.out.println("  Logged out. Returning to role selection.");
                    break;
                default:
                    System.out.println("  ✗ Invalid option. Please try again.");
            }
        }
    }

   //Session creation helpers

    private static Staff createStaffSession(Scanner scanner) {
        System.out.print("  Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Staff";
        return new Staff("STAFF001", name);
    }

    private static Student createStudentSession(Scanner scanner) {
        String studentId;
        while (true) {
            System.out.print("  Enter your Student Number (e.g. S1001): ");
            studentId = scanner.nextLine().trim();
            if (!studentId.isEmpty()) break;
            System.out.println("  ✗ Student number cannot be empty.");
        }

        System.out.print("  Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Student";

        return new Student(studentId, name);
    }
    //  BANNER
    
    private static void printBanner() {
        System.out.println("    CAMPUS EVENT MANAGEMENT SYSTEM        ");
        System.out.println("Richfield Graduate Institute of technology");
        System.out.println("     PROGRAMMING 731 Assignment           ");
        System.out.println();
    }
}