import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

public class EventManager {
    private ArrayList<Event> events;
    private Scanner scanner;

    public EventManager(ArrayList<Event> events, Scanner scanner) {
        this.events  = events;
        this.scanner = scanner;
    }

    public void createEvent() {
        System.out.println("\n\tCreate New Event");

        int eventId;
        while (true) {
            System.out.print("Enter Event ID (unique positive integer): ");
            try {
                eventId = Validation.parseEventId(scanner.nextLine());
                if (findEventById(eventId) != null) {
                    System.out.println("  ✗ Event ID " + eventId + " already exists. Try a different ID.");
                } else {
                    break; // unique and valid
                }
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }

        String eventName;
        while (true) {
            System.out.print("Enter Event Name: ");
            eventName = scanner.nextLine();
            try {
                Validation.requireNonEmpty(eventName, "Event name");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }

        String eventDate;
        while (true) {
            System.out.print("Enter Event Date (dd/mm/yyyy): ");
            eventDate = scanner.nextLine();
            try {
                Validation.validateDate(eventDate);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }

        String eventTime;
        while (true) {
            System.out.print("Enter Event Time (HH:mm): ");
            eventTime = scanner.nextLine();
            try {
                Validation.validateTime(eventTime);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }
        String location;
        while (true) {
            System.out.print("Enter Location: ");
            location = scanner.nextLine();
            try {
                Validation.requireNonEmpty(location, "Location");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }
        int maxParticipants;
        while (true) {
            System.out.print("Enter Maximum Participants: ");
            try {
                maxParticipants = Validation.parsePositiveInt(scanner.nextLine(), "Maximum participants");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        }
        Event newEvent = new Event(eventId, eventName.trim(), eventDate.trim(),
                                   eventTime.trim(), location.trim(), maxParticipants);
        events.add(newEvent);
        FileHandler.saveAll(events);

        System.out.println("  ✓ Event '" + eventName.trim() + "' (ID: " + eventId + ") created successfully.");
    }


    //update event - this allows staff to update the name, time or location of an event. It does not allow changing the date or max participants as that would affect registrations.        
    public void updateEvent() {
        System.out.println("\n Update Event");
        Event event = promptSelectEvent("Enter Event ID to update: ");
        if (event == null) return;
        if (event.isCancelled()) {
            System.out.println("  ✗ Cannot update a cancelled event.");
            return;
        }

        System.out.println("Updating: ");
        event.printSummary();
        System.out.println("\n  What would you like to update?");
        System.out.println("  1. Event Name");
        System.out.println("  2. Event Time");
        System.out.println("  3. Location");
        System.out.print("  Choice: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                System.out.print("  New Event Name: ");
                String newName = scanner.nextLine();
                try {
                    Validation.requireNonEmpty(newName, "Event name");
                    event.setEventName(newName.trim());
                    System.out.println("  ✓ Event name updated.");
                } catch (IllegalArgumentException e) {
                    System.out.println("  ✗ " + e.getMessage());
                    return;
                }
                break;

            case "2":
                System.out.print("  New Event Time (HH:mm): ");
                String newTime = scanner.nextLine();
                try {
                    Validation.validateTime(newTime);
                    event.setEventTime(newTime.trim());
                    System.out.println("  ✓ Event time updated.");
                } catch (IllegalArgumentException e) {
                    System.out.println("  ✗ " + e.getMessage());
                    return;
                }
                break;

            case "3":
                System.out.print("  New Location: ");
                String newLocation = scanner.nextLine();
                try {
                    Validation.requireNonEmpty(newLocation, "Location");
                    event.setLocation(newLocation.trim());
                    System.out.println("  ✓ Location updated.");
                } catch (IllegalArgumentException e) {
                    System.out.println("  ✗ " + e.getMessage());
                    return;
                }
                break;

            default:
                System.out.println("  ✗ Invalid choice. No changes made.");
                return;
        }

        FileHandler.saveAll(events);
    }
    
    //Cancel event
    public void cancelEvent() {
        System.out.println("\n Cancel Event");
        Event event = promptSelectEvent("Enter Event ID to cancel: ");
        if (event == null) return;
        if (event.isCancelled()) {
            System.out.println("  ✗ This event is already cancelled.");
            return;
        }

        System.out.print("  Are you sure you want to cancel '"
                + event.getEventName() + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes")) {
            event.setCancelled(true);
            FileHandler.saveAll(events);
            System.out.println("  ✓ Event '" + event.getEventName() + "' has been cancelled.");
        } else {
            System.out.println("  Cancellation aborted.");
        }
    }

    //  VIEW ALL EVENTS
    public void viewAllEvents() {
        System.out.println("\n\t\t\t\t\tAll Events");
        if (events.isEmpty()) {
            System.out.println("  No events found.");
            return;
        }
        System.out.printf("  %-9s | %-30s | %-16s | %-20s | %s%n",
                "ID", "Name", "Date Time", "Location", "Reg / Cap | WL");
        System.out.println("");
        for (Event e : events) {
            e.printSummary();
        }
    }

    //view participants & waitlist - this displays full details including participant and waitlist for one event. 
    public void viewParticipants() {
        System.out.println("\n View Participants & Waitlist");
        Event event = promptSelectEvent("Enter Event ID: ");
        if (event == null) return;
        event.printDetails();
    }

    //  sort events
    public void sortEvents() {
        System.out.println("\nSort Events");
        System.out.println("  1. Sort by Event Name (A-Z)");
        System.out.println("  2. Sort by Event Date (earliest first)");
        System.out.print("  Choice: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                events.sort(Comparator.comparing(e -> e.getEventName().toLowerCase()));
                System.out.println("  ✓ Events sorted by name.");
                break;

            case "2":
                events.sort(Comparator.comparingInt(e -> dateToSortKey(e.getEventDate())));
                System.out.println("  ✓ Events sorted by date.");
                break;

            default:
                System.out.println("  ✗ Invalid choice.");
                return;
        }

        viewAllEvents();
        FileHandler.saveAll(events); // persist new order
    }


    //  search events is shared by staff and students  
    public void searchEvents() {
        System.out.println("\n Search Events");
        System.out.println("  1. Search by Event Name");
        System.out.println("  2. Search by Event Date (dd/mm/yyyy)");
        System.out.print("  Choice: ");
        String choice = scanner.nextLine().trim();

        ArrayList<Event> results = new ArrayList<>();

        switch (choice) {
            case "1":
                System.out.print("  Enter name to search: ");
                String nameQuery = scanner.nextLine().trim().toLowerCase();
                for (Event e : events) {
                    if (e.getEventName().toLowerCase().contains(nameQuery)) {
                        results.add(e);
                    }
                }
                break;

            case "2":
                System.out.print("  Enter date (dd/mm/yyyy): ");
                String dateQuery = scanner.nextLine().trim();
                try {
                    Validation.validateDate(dateQuery);
                } catch (IllegalArgumentException e) {
                    System.out.println("  ✗ " + e.getMessage());
                    return;
                }
                for (Event e : events) {
                    if (e.getEventDate().equals(dateQuery)) {
                        results.add(e);
                    }
                }
                break;

            default:
                System.out.println("  ✗ Invalid choice.");
                return;
        }

        if (results.isEmpty()) {
            System.out.println("  No events found matching your search.");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (Event e : results) {
                e.printDetails();
            }
        }
    }

    
    // Package- level helpers and this is also used by RegistrationManager too
    public Event findEventById(int id) {
        for (Event e : events) {
            if (e.getEventId() == id) return e;
        }
        return null;
    }

    //  Private helpers 
    private Event promptSelectEvent(String prompt) {
        System.out.print(prompt);
        try {
            int id = Validation.parseEventId(scanner.nextLine());
            Event e = findEventById(id);
            if (e == null) {
                System.out.println("  ✗ No event found with ID " + id + ".");
            }
            return e;
        } catch (IllegalArgumentException e) {
            System.out.println("  ✗ " + e.getMessage());
            return null;
        }
    }

    private int dateToSortKey(String date) {
        try {
            // parts[0]=dd  parts[1]=mm  parts[2]=yyyy
            String[] parts = date.split("/");
            return Integer.parseInt(parts[2] + parts[1] + parts[0]);
        } catch (Exception e) {
            return 0; // malformed dates sort to front
        }
    }
}