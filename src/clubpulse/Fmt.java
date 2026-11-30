package clubpulse;

import clubhub.*;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

/** Small formatting helpers shared by all screens. */
public final class Fmt {
    private Fmt() {
    }

    public static String money(double value) {
        return String.format(Locale.US, "EGP %,.2f", value);
    }

    public static String day(DayOfWeek day) {
        return day.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    public static String shortDay(DayOfWeek day) {
        return day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }

    public static String time(Schedule s) {
        return s.getStart() + " to " + s.getEnd();
    }

    public static String slot(Schedule s) {
        return shortDay(s.getDay()) + " " + time(s);
    }

    public static String places(SportsActivity a) {
        return a.getEnrolledCount() + " of " + a.getCapacity();
    }

    public static String discount(Member m) {
        return Math.round(m.getDiscountRate() * 100) + "% off activities";
    }
}
