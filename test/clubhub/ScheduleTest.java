package clubhub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the weekly time slot: validation, duration and the overlap rule. */
@DisplayName("Schedule - validation, duration and overlap")
class ScheduleTest {

    private static final LocalTime NINE = LocalTime.of(9, 0);
    private static final LocalTime TEN = LocalTime.of(10, 0);

    @Test
    @DisplayName("a valid slot keeps its fields and prints the way the timetable shows it")
    void validSlotKeepsItsFields() {
        Schedule s = new Schedule(DayOfWeek.MONDAY, NINE, TEN, "Pool");

        assertAll("slot",
                () -> assertEquals(DayOfWeek.MONDAY, s.getDay()),
                () -> assertEquals(NINE, s.getStart()),
                () -> assertEquals(TEN, s.getEnd()),
                () -> assertEquals("Pool", s.getVenue()),
                () -> assertEquals("MONDAY 09:00-10:00 @ Pool", s.toString()));
    }

    @Test
    @DisplayName("an end time before the start time is rejected")
    void rejectsEndBeforeStart() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Schedule(DayOfWeek.MONDAY, TEN, NINE, "Pool"));
        assertEquals("End time must be after start time", e.getMessage());
    }

    @Test
    @DisplayName("a zero-length slot is rejected")
    void rejectsZeroLengthSlot() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Schedule(DayOfWeek.MONDAY, NINE, NINE, "Pool"));
        assertEquals("End time must be after start time", e.getMessage());
    }

    @Test
    @DisplayName("a blank venue is rejected")
    void rejectsBlankVenue() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Schedule(DayOfWeek.MONDAY, NINE, TEN, "   "));
        assertEquals("Schedule needs day, start, end and venue", e.getMessage());
    }

    @Test
    @DisplayName("a missing day is rejected")
    void rejectsNullDay() {
        assertThrows(IllegalArgumentException.class, () -> new Schedule(null, NINE, TEN, "Pool"));
    }

    @Test
    @DisplayName("duration is the real difference in hours, including half hours")
    void durationInHours() {
        assertAll("durations",
                () -> assertEquals(1.0, new Schedule(DayOfWeek.MONDAY, NINE, TEN, "Pool").getDurationHours(), 0.001),
                () -> assertEquals(1.5, new Schedule(DayOfWeek.MONDAY, NINE, LocalTime.of(10, 30), "Pool")
                        .getDurationHours(), 0.001),
                () -> assertEquals(0.75, new Schedule(DayOfWeek.MONDAY, NINE, LocalTime.of(9, 45), "Pool")
                        .getDurationHours(), 0.001));
    }

    @Test
    @DisplayName("two slots that only touch do not overlap, one shared minute does")
    void overlapBoundaries() {
        Schedule nineToTen = new Schedule(DayOfWeek.MONDAY, NINE, TEN, "Pool");
        Schedule tenToEleven = new Schedule(DayOfWeek.MONDAY, TEN, LocalTime.of(11, 0), "Pool");
        Schedule almostTen = new Schedule(DayOfWeek.MONDAY, LocalTime.of(9, 59), LocalTime.of(11, 0), "Pool");

        assertAll("overlap",
                () -> assertFalse(nineToTen.overlaps(tenToEleven), "touching ranges do not overlap"),
                () -> assertTrue(nineToTen.overlaps(almostTen), "one shared minute is an overlap"),
                () -> assertTrue(almostTen.overlaps(nineToTen), "overlap is symmetric"),
                () -> assertFalse(nineToTen.overlaps(
                        new Schedule(DayOfWeek.TUESDAY, NINE, TEN, "Pool")), "another day never overlaps"));
    }

    @Test
    @DisplayName("a slot contained inside another one overlaps it")
    void containedSlotOverlaps() {
        Schedule outer = new Schedule(DayOfWeek.MONDAY, NINE, LocalTime.of(12, 0), "Pool");
        Schedule inner = new Schedule(DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(11, 0), "Pool");
        assertTrue(outer.overlaps(inner));
    }
}
