import java.util.ArrayList;
import java.util.Scanner;
public class RegistrationManager {

    private ArrayList<Event> events;
    private EventManager     eventManager;
    private Scanner          scanner;

    public RegistrationManager(ArrayList<Event> events,
                               EventManager eventManager,
                               Scanner scanner) {
        this.events       = events;
        this.eventManager = eventManager;
        this.scanner      = scanner;
    }

  
    //view avaulable events - Displays only the non-cancelled events to students
    public void viewAvailableEvents() {
        System.out.println("\n─── Available Events ───────────────────────");
        boolean found = false;
        for (Event e : events) {
            if (!e.isCancelled()) {
                e.printSummary();
                found = true;
            }
        }
        if (!found) {
            System.out.println("  No events are currently available.");
        }
    }

    // regsiter for event - Handles both registration and waitlisting logic, with all necessary guards and messages
    public void registerForEvent(String studentId) {
        System.out.println("\n─── Register for Event ─────────────────────");
        viewAvailableEvents();

        System.out.print("\nEnter Event ID to register for: ");
        Event event = getEventFromInput();
        if (event == null) return;
        if (event.isCancelled()) {
            System.out.println("  ✗ This event has been cancelled and is not open for registration.");
            return;
        }
        if (event.isAlreadyInvolved(studentId)) {
            System.out.println("  ✗ You are already registered or waitlisted for '"
                    + event.getEventName() + "'.");
            return;
        }
        if (event.hasSpace()) {
            event.addRegistered(studentId);
            FileHandler.saveAll(events);
            System.out.println("  ✓ Successfully registered for '" + event.getEventName() + "'.");
        } else {
            event.addToWaitlist(studentId);
            FileHandler.saveAll(events);
            System.out.println("Event is full. You have been added to the waitlist for '"
                    + event.getEventName() + "' (Position: " + event.getWaitlist().size() + ").");
        }
    }

    //cancel registration    
    public void cancelRegistration(String studentId) {
        System.out.println("\n─── Cancel Registration ────────────────────");
        System.out.println("Your current registrations:");
        boolean hasAny = false;
        for (Event e : events) {
            if (e.getRegisteredParticipants().contains(studentId)) {
                System.out.print("  [Registered]  ");
                e.printSummary();
                hasAny = true;
            } else if (e.getWaitlist().contains(studentId)) {
                System.out.print("  [Waitlisted]  ");
                e.printSummary();
                hasAny = true;
            }
        }
        if (!hasAny) {
            System.out.println("  You have no current registrations or waitlist entries.");
            return;
        }
        System.out.print("\nEnter Event ID to cancel: ");
        Event event = getEventFromInput();
        if (event == null) return;

        if (event.getRegisteredParticipants().contains(studentId)) {
            event.removeRegistered(studentId);
            FileHandler.saveAll(events);
            System.out.println("  ✓ Registration cancelled for '" + event.getEventName() + "'.");

            if (!event.getWaitlist().isEmpty()) {
                promoteWaitlistedStudentAsync(event);
            }
            return;
        }

        if (event.getWaitlist().contains(studentId)) {
            event.removeFromWaitlist(studentId);
            FileHandler.saveAll(events);
            System.out.println("  ✓ Removed from waitlist for '" + event.getEventName() + "'.");
            return;
        }

        System.out.println("  ✗ You are not registered or waitlisted for '"
                + event.getEventName() + "'.");
    }

   
    //view registration status and shows all events the student is registered or waitlisted for, along with their status and waitlist position if applicable. 
    public void viewMyStatus(String studentId) {
        System.out.println("\n─── My Registration Status ─────────────────");
        boolean found = false;
        for (Event e : events) {
            if (e.getRegisteredParticipants().contains(studentId)) {
                System.out.printf("  %-12s | ", "REGISTERED");
                e.printSummary();
                found = true;
            } else if (e.getWaitlist().contains(studentId)) {
                // Calculate waitlist position
                int pos = 1;
                for (String id : e.getWaitlist()) {
                    if (id.equals(studentId)) break;
                    pos++;
                }
                System.out.printf("  %-12s | (Position %d) ", "WAITLISTED", pos);
                e.printSummary();
                found = true;
            }
        }
        if (!found) {
            System.out.println("  You have no current registrations or waitlist entries.");
        }
    }

    private void promoteWaitlistedStudentAsync(Event event) {
        Thread promotionThread = new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            String promoted = event.promoteFromWaitlist();
            if (promoted != null) {
                event.addRegistered(promoted);
                FileHandler.saveAll(events);

                System.out.println("\n  [SYSTEM] Registration cancelled. Student "
                        + promoted + " has been promoted from the waitlist to the event '"
                        + event.getEventName() + "'.");
                System.out.print("  Enter choice: "); // re-prompt so menu looks clean
            }
        });

        promotionThread.setDaemon(false);
        promotionThread.start();
    }
    private Event getEventFromInput() {
        try {
            int id = Validation.parseEventId(scanner.nextLine());
            Event e = eventManager.findEventById(id);
            if (e == null) {
                System.out.println("  ✗ No event found with ID " + id + ".");
            }
            return e;
        } catch (IllegalArgumentException e) {
            System.out.println("  ✗ " + e.getMessage());
            return null;
        }
    }
}