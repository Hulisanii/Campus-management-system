import java.util.regex.Pattern;
public class Validation {
    private static final Pattern DATE_PATTERN =
            Pattern.compile("^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/\\d{4}$");

    private static final Pattern TIME_PATTERN =
            Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private Validation() {}
    public static void requireNonEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
    }
    public static void validateDate(String date) {
        requireNonEmpty(date, "Event date");
        if (!DATE_PATTERN.matcher(date.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Invalid date format. Expected dd/mm/yyyy (e.g. 15/08/2025).");
        }
    }
    public static void validateTime(String time) {
        requireNonEmpty(time, "Event time");
        if (!TIME_PATTERN.matcher(time.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Invalid time format. Expected HH:mm (e.g. 09:30 or 14:00).");
        }
    }
    public static void validateMaxParticipants(int max) {
        if (max <= 0) {
            throw new IllegalArgumentException(
                    "Maximum participants must be a positive number (> 0).");
        }
    }
    public static int parsePositiveInt(String input, String label) {
        try {
            int value = Integer.parseInt(input.trim());
            if (value <= 0) {
                throw new IllegalArgumentException(label + " must be a positive number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a whole number (e.g. 5).");
        }
    }
    public static int parseEventId(String input) {
        try {
            int id = Integer.parseInt(input.trim());
            if (id < 1) {
                throw new IllegalArgumentException("Event ID must be a positive integer.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Event ID must be a numeric value.");
        }
    }
}