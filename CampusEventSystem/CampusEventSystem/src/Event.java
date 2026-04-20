import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Event {

    //Fields 
    private int    eventId;
    private String eventName;
    private String eventDate;      // stored as dd/mm/yyyy
    private String eventTime;      // stored as HH:mm 
    private String location;
    private int    maxParticipants;
    private boolean cancelled;

    // Registered participants
    private ArrayList<String> registeredParticipants;

    private Queue<String> waitlist;

    //Constructor of the event class
    public Event(int eventId, String eventName, String eventDate,
                 String eventTime, String location, int maxParticipants) {
        this.eventId            = eventId;
        this.eventName          = eventName;
        this.eventDate          = eventDate;
        this.eventTime          = eventTime;
        this.location           = location;
        this.maxParticipants    = maxParticipants;
        this.cancelled          = false;
        this.registeredParticipants = new ArrayList<>();
        this.waitlist               = new LinkedList<>();
    }


    public boolean hasSpace() {
        return registeredParticipants.size() < maxParticipants;
    }

    public boolean isAlreadyInvolved(String studentId) {
        return registeredParticipants.contains(studentId)
                || waitlist.contains(studentId);
    }

    public void addRegistered(String studentId) {
        registeredParticipants.add(studentId);
    }

    public void addToWaitlist(String studentId) {
        waitlist.add(studentId);
    }

    public boolean removeRegistered(String studentId) {
        return registeredParticipants.remove(studentId);
    }

    public boolean removeFromWaitlist(String studentId) {
        return waitlist.remove(studentId);
    }

    public String promoteFromWaitlist() {
        return waitlist.poll();
    }

   
    public void printSummary() {
        String status = cancelled ? " [CANCELLED]" : "";
        System.out.printf("  ID: %-5d | %-30s | %s %s | %-20s | Reg: %d/%d | Waitlist: %d%s%n",
                eventId,
                eventName,
                eventDate, eventTime,
                location,
                registeredParticipants.size(), maxParticipants,
                waitlist.size(),
                status);
    }

    // Prints full event details including participant and waitlist lists
    public void printDetails() {
        System.out.println("");
        System.out.println("  Event ID   : " + eventId);
        System.out.println("  Name       : " + eventName + (cancelled ? " [CANCELLED]" : ""));
        System.out.println("  Date       : " + eventDate);
        System.out.println("  Time       : " + eventTime);
        System.out.println("  Location   : " + location);
        System.out.println("  Capacity   : " + registeredParticipants.size() + " / " + maxParticipants);
        System.out.println("  Registered : " + (registeredParticipants.isEmpty() ? "(none)" : String.join(", ", registeredParticipants)));
        System.out.println("  Waitlist   : " + (waitlist.isEmpty()  ? "(none)" : String.join(", ", waitlist)));
        System.out.println("");
    }

    // Getters / Setters 
    public int    getEventId()            { return eventId;    }
    public String getEventName()          { return eventName;  }
    public String getEventDate()          { return eventDate;  }
    public String getEventTime()          { return eventTime;  }
    public String getLocation()           { return location;   }
    public int    getMaxParticipants()    { return maxParticipants; }
    public boolean isCancelled()          { return cancelled;  }

    public ArrayList<String>  getRegisteredParticipants() { return registeredParticipants; }
    public Queue<String>      getWaitlist()               { return waitlist; }

    public void setEventName(String eventName) { this.eventName = eventName; }
    public void setEventTime(String eventTime) { this.eventTime = eventTime; }
    public void setLocation(String location)   { this.location  = location;  }
    public void setCancelled(boolean cancelled){ this.cancelled = cancelled; }
}