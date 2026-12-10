package clubhub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the activity hierarchy: the three fee formulas, capacity,
 * the full-activity exception and the natural ordering.
 */
@DisplayName("Activities - polymorphic fees, capacity and ordering")
class ActivityFeeTest {

    private static Coach ali() {
        return new Coach("C1", "Ali Hassan", "01012345678", "ali@clubpulse.com", "Football", 150);
    }

    private static Coach sara() {
        return new Coach("C2", "Sara Nabil", "01122334455", "sara@clubpulse.com", "Swimming", 200);
    }

    private static Schedule sch(DayOfWeek day, int h1, int h2, String venue) {
        return new Schedule(day, LocalTime.of(h1, 0), LocalTime.of(h2, 0), venue);
    }

    private static StandardMember omar() {
        return new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com");
    }

    private static StudentMember amr() {
        return new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123");
    }

    private static PremiumMember laila() {
        return new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12");
    }

    private static GroupClass swim() {
        return new GroupClass("A1", "Morning Swim", sara(), sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 2, 100);
    }

    @Test
    @DisplayName("a group class gives the full membership discount")
    void groupClassAppliesFullDiscount() {
        GroupClass g = swim();
        assertAll("group class fees",
                () -> assertEquals(100.0, g.calculateFee(omar()), 0.001),
                () -> assertEquals(90.0, g.calculateFee(amr()), 0.001),
                () -> assertEquals(80.0, g.calculateFee(laila()), 0.001),
                () -> assertEquals("Group Class", g.getActivityType()));
    }

    @Test
    @DisplayName("a personal training session costs the coach rate times the duration")
    void personalTrainingUsesCoachRateAndDuration() {
        PersonalTraining oneHour = new PersonalTraining("A3", "PT with Ali", ali(),
                sch(DayOfWeek.TUESDAY, 10, 11, "Gym"));
        PersonalTraining twoHours = new PersonalTraining("A4", "Long PT", ali(),
                sch(DayOfWeek.TUESDAY, 12, 14, "Gym"));

        assertAll("personal training",
                () -> assertEquals(150.0, oneHour.getBaseFee(), 0.001),
                () -> assertEquals(300.0, twoHours.getBaseFee(), 0.001),
                () -> assertEquals(1, oneHour.getCapacity(), "a PT slot holds one member"),
                () -> assertEquals(150.0, oneHour.calculateFee(omar()), 0.001),
                () -> assertEquals(135.0, oneHour.calculateFee(amr()), 0.001),
                () -> assertEquals(120.0, oneHour.calculateFee(laila()), 0.001),
                () -> assertEquals("Personal Training", oneHour.getActivityType()));
    }

    @Test
    @DisplayName("a tournament applies half the discount plus the flat insurance fee")
    void tournamentAppliesHalfDiscountAndInsurance() {
        Tournament cup = new Tournament("A5", "Summer Cup", ali(),
                sch(DayOfWeek.FRIDAY, 15, 18, "Field 2"), 16, 250);

        assertAll("tournament fees",
                () -> assertEquals(275.0, cup.calculateFee(omar()), 0.001),
                () -> assertEquals(262.5, cup.calculateFee(amr()), 0.001),
                () -> assertEquals(250.0, cup.calculateFee(laila()), 0.001),
                () -> assertEquals(25.0, Tournament.INSURANCE, 0.001),
                () -> assertEquals("Tournament", cup.getActivityType()));
    }

    @Test
    @DisplayName("an activity is full only once the capacity is reached")
    void isFullAtCapacityBoundary() throws Exception {
        GroupClass g = swim();          // capacity 2

        assertFalse(g.isFull());
        g.addParticipant(omar());
        assertFalse(g.isFull(), "1 of 2 is not full");
        g.addParticipant(amr());
        assertTrue(g.isFull(), "2 of 2 is full");
        assertEquals(2, g.getEnrolledCount());
    }

    @Test
    @DisplayName("adding a member to a full activity throws with the activity name and capacity")
    void addingToFullActivityThrows() throws Exception {
        GroupClass g = swim();
        g.addParticipant(omar());
        g.addParticipant(amr());

        ActivityFullException e = assertThrows(ActivityFullException.class, () -> g.addParticipant(laila()));

        assertAll("full activity",
                () -> assertEquals("Activity 'Morning Swim' is full (capacity 2)", e.getMessage()),
                () -> assertFalse(g.hasParticipant(laila())),
                () -> assertEquals(2, g.getEnrolledCount()));
    }

    @Test
    @DisplayName("the same person cannot be added twice, even as a different object")
    void addingSameMemberTwiceIsIgnored() throws Exception {
        GroupClass g = swim();
        g.addParticipant(omar());
        g.addParticipant(new StandardMember("M1", "Omar Again", "01011112222", "omar@mail.com"));

        assertEquals(1, g.getEnrolledCount());
    }

    @Test
    @DisplayName("a participant can be removed again")
    void removeParticipant() throws Exception {
        GroupClass g = swim();
        g.addParticipant(omar());

        assertTrue(g.hasParticipant(omar()));
        g.removeParticipant(omar());
        assertFalse(g.hasParticipant(omar()));
        assertEquals(0, g.getEnrolledCount());
    }

    @Test
    @DisplayName("capacity must be positive and the fee cannot be negative")
    void constructorGuards() {
        IllegalArgumentException capacity = assertThrows(IllegalArgumentException.class,
                () -> new GroupClass("A9", "Zero", sara(), sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 0, 100));
        IllegalArgumentException fee = assertThrows(IllegalArgumentException.class,
                () -> new GroupClass("A9", "Negative", sara(), sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 5, -1));

        assertAll("guards",
                () -> assertEquals("Capacity must be positive", capacity.getMessage()),
                () -> assertEquals("Fee cannot be negative", fee.getMessage()),
                () -> assertEquals(0.0, new GroupClass("A9", "Free", sara(),
                        sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 5, 0).getBaseFee(), 0.001));
    }

    @Test
    @DisplayName("activities compare by day, then start time, then fee")
    void compareToOrdersByDayStartAndFee() {
        GroupClass mondayEarly = new GroupClass("A1", "Early", sara(), sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 5, 100);
        GroupClass mondayLate = new GroupClass("A2", "Late", sara(), sch(DayOfWeek.MONDAY, 17, 18, "Pool"), 5, 100);
        GroupClass tuesday = new GroupClass("A3", "Tuesday", sara(), sch(DayOfWeek.TUESDAY, 9, 10, "Pool"), 5, 100);
        GroupClass sameSlotCheaper = new GroupClass("A4", "Cheaper", ali(), sch(DayOfWeek.MONDAY, 9, 10, "Gym"), 5, 50);
        GroupClass sameSlotSameFee = new GroupClass("A5", "Twin", ali(), sch(DayOfWeek.MONDAY, 9, 10, "Gym"), 5, 100);

        assertAll("compareTo",
                () -> assertTrue(mondayEarly.compareTo(mondayLate) < 0),
                () -> assertTrue(mondayLate.compareTo(tuesday) < 0),
                () -> assertTrue(sameSlotCheaper.compareTo(mondayEarly) < 0),
                () -> assertEquals(0, mondayEarly.compareTo(sameSlotSameFee)));
    }

    @Test
    @DisplayName("an activity exposes its coach and its slot")
    void exposesCoachAndSchedule() {
        Coach sara = sara();
        Schedule slot = sch(DayOfWeek.MONDAY, 9, 10, "Pool");
        GroupClass g = new GroupClass("A1", "Morning Swim", sara, slot, 2, 100);

        assertAll("coach and slot",
                () -> assertSame(sara, g.getCoach()),
                () -> assertSame(slot, g.getSchedule()),
                () -> assertEquals("A1", g.getId()),
                () -> assertEquals("Morning Swim", g.getName()),
                () -> assertEquals(2, g.getCapacity()),
                () -> assertEquals(100.0, g.getBaseFee(), 0.001));
    }

    @Test
    @DisplayName("the participant list handed out cannot be changed from outside")
    void participantsAreReadOnly() throws Exception {
        GroupClass g = swim();
        g.addParticipant(omar());

        List<Member> participants = g.getParticipants();
        assertThrows(UnsupportedOperationException.class, () -> participants.clear());
    }

    @Test
    @DisplayName("toString names the activity type, the slot and the free places")
    void toStringShowsActivityState() throws Exception {
        GroupClass g = swim();
        g.addParticipant(omar());

        String text = g.toString();
        assertAll("toString",
                () -> assertTrue(text.startsWith("[Group Class] A1 Morning Swim"), text),
                () -> assertTrue(text.contains("MONDAY 09:00-10:00 @ Pool"), text),
                () -> assertTrue(text.contains("1/2"), text),
                () -> assertTrue(text.contains("base 100.00"), text));
    }
}
