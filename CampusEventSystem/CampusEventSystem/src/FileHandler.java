import java.io.*;
import java.util.*;
public class FileHandler {
    private static final String EVENTS_FILE        = "data/events.dat";
    private static final String REGISTRATIONS_FILE = "data/registrations.dat";
    private static final String WAITLISTS_FILE     = "data/waitlists.dat";
    private FileHandler() {}

    public static void saveEvents(List<Event> events) {
        ensureDataDirExists();
        try (PrintWriter pw = new PrintWriter(new FileWriter(EVENTS_FILE))) {
            for (Event e : events) {
                pw.println(
                    e.getEventId()         + "|" +
                    e.getEventName()       + "|" +
                    e.getEventDate()       + "|" +
                    e.getEventTime()       + "|" +
                    e.getLocation()        + "|" +
                    e.getMaxParticipants() + "|" +
                    e.isCancelled()
                );
            }
        } catch (IOException ex) {
            System.out.println("[FileHandler] ERROR saving events: " + ex.getMessage());
        }
    }

    public static void saveRegistrations(List<Event> events) {
        ensureDataDirExists();
        try (PrintWriter pw = new PrintWriter(new FileWriter(REGISTRATIONS_FILE))) {
            for (Event e : events) {
                for (String studentId : e.getRegisteredParticipants()) {
                    pw.println(e.getEventId() + "|" + studentId);
                }
            }
        } catch (IOException ex) {
            System.out.println("[FileHandler] ERROR saving registrations: " + ex.getMessage());
        }
    }

   
    public static void saveWaitlists(List<Event> events) {
        ensureDataDirExists();
        try (PrintWriter pw = new PrintWriter(new FileWriter(WAITLISTS_FILE))) {
            for (Event e : events) {
                for (String studentId : e.getWaitlist()) {
                    pw.println(e.getEventId() + "|" + studentId);
                }
            }
        } catch (IOException ex) {
            System.out.println("[FileHandler] ERROR saving waitlists: " + ex.getMessage());
        }
    }

    public static void saveAll(List<Event> events) {
        saveEvents(events);
        saveRegistrations(events);
        saveWaitlists(events);
    }

    public static ArrayList<Event> loadAll() {
        ArrayList<Event> events = loadEvents();
        loadRegistrations(events);
        loadWaitlists(events);
        return events;
    }

    private static ArrayList<Event> loadEvents() {
        ArrayList<Event> events = new ArrayList<>();
        File f = new File(EVENTS_FILE);
        if (!f.exists()) return events; // no saved data yet

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue; // malformed line, skip

                int     id        = Integer.parseInt(parts[0]);
                String  name      = parts[1];
                String  date      = parts[2];
                String  time      = parts[3];
                String  location  = parts[4];
                int     maxP      = Integer.parseInt(parts[5]);
                boolean cancelled = Boolean.parseBoolean(parts[6]);

                Event e = new Event(id, name, date, time, location, maxP);
                e.setCancelled(cancelled);
                events.add(e);
            }
        } catch (IOException | NumberFormatException ex) {
            System.out.println("[FileHandler] ERROR loading events: " + ex.getMessage());
        }
        return events;
    }

    private static void loadRegistrations(ArrayList<Event> events) {
        File f = new File(REGISTRATIONS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 2) continue;

                int    eventId   = Integer.parseInt(parts[0]);
                String studentId = parts[1];

                Event target = findById(events, eventId);
                if (target != null) {
                    target.addRegistered(studentId);
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.out.println("[FileHandler] ERROR loading registrations: " + ex.getMessage());
        }
    }

    private static void loadWaitlists(ArrayList<Event> events) {
        File f = new File(WAITLISTS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 2) continue;

                int    eventId   = Integer.parseInt(parts[0]);
                String studentId = parts[1];

                Event target = findById(events, eventId);
                if (target != null) {
                    target.addToWaitlist(studentId);
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.out.println("[FileHandler] ERROR loading waitlists: " + ex.getMessage());
        }
    }

    //Private helpers - Finds an event by ID in a list, returns null if not found
    private static Event findById(ArrayList<Event> events, int id) {
        for (Event e : events) {
            if (e.getEventId() == id) return e;
        }
        return null;
    }

    private static void ensureDataDirExists() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
    }
}