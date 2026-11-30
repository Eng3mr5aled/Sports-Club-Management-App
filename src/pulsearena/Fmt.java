package pulsearena;

import clubhub.Schedule;

import java.time.format.TextStyle;
import java.util.Locale;

/** Small formatting helpers shared by all screens. */
public final class Fmt {
    private Fmt() {}
    public static String money(double v) { return String.format("EGP %,.2f", v); }
    public static String slot(Schedule s) {
        return s.getDay().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + s.getStart() + "-" + s.getEnd();
    }
    public static String initials(String name) {
        String[] p = name.trim().split("\\s+");
        String r = p[0].substring(0, 1);
        if (p.length > 1) r += p[p.length - 1].substring(0, 1);
        return r.toUpperCase();
    }
}
