package pulsearena;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** GUI-only extra data (date of birth from the DatePicker); Part 1 does not store it. */
public final class MemberExtras {
    private static final Map<String, LocalDate> BIRTHDAYS = new HashMap<>();
    private MemberExtras() {}
    public static void setBirthDate(String memberId, LocalDate d) { if (d != null) BIRTHDAYS.put(memberId, d); }
    public static LocalDate getBirthDate(String memberId) { return BIRTHDAYS.get(memberId); }
}
