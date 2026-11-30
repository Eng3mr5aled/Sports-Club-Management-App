package clubpulse;

import java.time.LocalTime;

/** Reads numbers and times typed by the user and explains what is wrong with them. */
public final class Input {
    private Input() {
    }

    /** Rejects text, negative values, NaN and Infinity. */
    public static double amount(String text, String what) {
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number, for example 80 or 99.5.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(what + " must be a normal number, for example 80 or 99.5.");
        }
        if (value < 0) throw new IllegalArgumentException(what + " cannot be negative.");
        return value;
    }

    public static int capacity(String text) {
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Capacity must be a whole number.");
        }
        if (value <= 0) throw new IllegalArgumentException("Capacity must be a positive whole number.");
        return value;
    }

    /** Accepts 9:00 or 18:30. */
    public static LocalTime time(String text, String what) {
        if (!text.matches("([01]?\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException(what + " must look like 18:30.");
        }
        String[] parts = text.split(":");
        return LocalTime.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
}
