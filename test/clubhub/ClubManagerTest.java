package clubhub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the facade the GUI talks to. Everything here goes through
 * ClubManager's public API only: no database, no files, no JavaFX.
 */
@DisplayName("ClubManager - members, activities, enrollment, payments")
class ClubManagerTest {

    private ClubManager club;
    private Coach ali;
    private Coach sara;
    private StandardMember omar;
    private PremiumMember laila;
    private StudentMember amr;
    private GroupClass morningSwim;
    private GroupClass footballDrills;
    private PersonalTraining ptWithAli;
    private Tournament summerCup;
    private GroupClass freeTrial;

    private static Schedule sch(DayOfWeek day, int h1, int m1, int h2, int m2, String venue) {
        return new Schedule(day, LocalTime.of(h1, m1), LocalTime.of(h2, m2), venue);
    }

    @BeforeEach
    void setUp() throws Exception {
        club = new ClubManager();

        ali = new Coach("C1", "Ali Hassan", "01012345678", "ali@clubpulse.com", "Football", 150);
        sara = new Coach("C2", "Sara Nabil", "01122334455", "sara@clubpulse.com", "Swimming", 200);
        club.addCoach(ali);
        club.addCoach(sara);

        omar = new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com");
        laila = new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12");
        amr = new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123");
        club.addMember(omar);
        club.addMember(laila);
        club.addMember(amr);

        morningSwim = new GroupClass("A1", "Morning Swim", sara, sch(DayOfWeek.MONDAY, 9, 0, 10, 0, "Pool"), 2, 100);
        footballDrills = new GroupClass("A2", "Football Drills", ali, sch(DayOfWeek.MONDAY, 17, 0, 19, 0, "Field 1"), 20, 80);
        ptWithAli = new PersonalTraining("A3", "PT with Ali", ali, sch(DayOfWeek.TUESDAY, 10, 0, 11, 0, "Gym"));
        summerCup = new Tournament("A4", "Summer Cup", ali, sch(DayOfWeek.FRIDAY, 15, 0, 18, 0, "Field 2"), 16, 250);
        freeTrial = new GroupClass("A5", "Free Trial", sara, sch(DayOfWeek.WEDNESDAY, 18, 0, 19, 0, "Studio"), 5, 0);

        club.addActivity(morningSwim);
        club.addActivity(footballDrills);
        club.addActivity(ptWithAli);
        club.addActivity(summerCup);
        club.addActivity(freeTrial);
    }

    private static List<String> ids(List<SportsActivity> activities) {
        List<String> result = new ArrayList<>();
        for (SportsActivity a : activities) result.add(a.getId());
        return result;
    }

    // ---------------------------------------------------------------- members

    @Test
    @DisplayName("a registered member can be found again by id")
    void findsMemberById() throws Exception {
        assertSame(omar, club.findMember("M1"));
        assertEquals(3, club.getMembers().size());
    }

    @Test
    @DisplayName("registering the same member id twice is rejected")
    void rejectsDuplicateMemberId() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> club.addMember(new StandardMember("M1", "Another Omar", "01099999999", "o2@mail.com")));
        assertEquals("Duplicate member id M1", e.getMessage());
    }

    @Test
    @DisplayName("an unknown member id throws MemberNotFoundException with the id in the message")
    void unknownMemberThrows() {
        MemberNotFoundException e = assertThrows(MemberNotFoundException.class, () -> club.findMember("M99"));
        assertEquals("No member found with id 'M99'", e.getMessage());
    }

    @Test
    @DisplayName("member search ignores case and returns nothing when nobody matches")
    void searchMembersIgnoresCase() {
        assertAll("search",
                () -> assertEquals(1, club.searchMembers("OMAR").size()),
                () -> assertEquals(1, club.searchMembers("la").size()),
                () -> assertTrue(club.searchMembers("zzz").isEmpty()));
    }

    // ------------------------------------------------------------- activities

    @Test
    @DisplayName("an activity clashing on the same venue is rejected even with another coach")
    void rejectsVenueClash() {
        GroupClass aqua = new GroupClass("A9", "Aqua Aerobics", ali,
                sch(DayOfWeek.MONDAY, 9, 30, 10, 30, "pool"), 5, 90);   // venue matches ignoring case
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () -> club.addActivity(aqua));
        assertTrue(e.getMessage().contains("clashes with 'Morning Swim'"), e.getMessage());
        assertEquals(5, club.getActivities().size());
    }

    @Test
    @DisplayName("an activity clashing on the same coach is rejected even in another venue")
    void rejectsCoachClash() {
        GroupClass laps = new GroupClass("A9", "Laps", sara,
                sch(DayOfWeek.MONDAY, 9, 0, 10, 0, "Pool 2"), 5, 90);
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () -> club.addActivity(laps));
        assertTrue(e.getMessage().contains("'Laps'"), e.getMessage());
    }

    @Test
    @DisplayName("a slot that starts exactly when another ends is accepted")
    void acceptsTouchingSlots() throws Exception {
        club.addActivity(new GroupClass("A9", "Late Swim", sara,
                sch(DayOfWeek.MONDAY, 10, 0, 11, 0, "Pool"), 5, 90));
        assertEquals(6, club.getActivities().size());
    }

    @Test
    @DisplayName("the same time with a different coach and venue is accepted")
    void acceptsParallelActivityElsewhere() throws Exception {
        club.addActivity(new GroupClass("A9", "Yoga", ali,
                sch(DayOfWeek.MONDAY, 9, 0, 10, 0, "Studio"), 5, 90));
        assertEquals(6, club.getActivities().size());
    }

    @Test
    @DisplayName("looking up an unknown activity id throws IllegalArgumentException")
    void unknownActivityThrows() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> club.findActivity("A99"));
        assertEquals("No activity with id A99", e.getMessage());
    }

    // ------------------------------------------------------------- enrollment

    @Test
    @DisplayName("enrolling records the enrollment and one paid activity payment")
    void enrollRecordsEnrollmentAndPayment() throws Exception {
        Enrollment e = club.enroll("M3", "A1");

        assertAll("enrollment and its payment",
                () -> assertTrue(e.isActive()),
                () -> assertSame(amr, e.getMember()),
                () -> assertSame(morningSwim, e.getActivity()),
                () -> assertTrue(morningSwim.hasParticipant(amr)),
                () -> assertEquals(1, club.getPayments().size()),
                () -> assertEquals(90.0, club.getPayments().get(0).getAmount(), 0.001),   // Student: 10% off 100
                () -> assertTrue(club.getPayments().get(0).isPaid()),
                () -> assertEquals(90.0, club.totalRevenue(), 0.001));
    }

    @Test
    @DisplayName("a free activity creates no payment at all")
    void freeActivityCreatesNoPayment() throws Exception {
        club.enroll("M1", "A5");

        assertAll("free enrollment",
                () -> assertEquals(1, club.getEnrollments().size()),
                () -> assertTrue(club.getPayments().isEmpty()),
                () -> assertEquals(0.0, club.totalRevenue(), 0.001));
    }

    @Test
    @DisplayName("enrolling in a full activity throws ActivityFullException and changes nothing")
    void enrollIntoFullActivityThrows() throws Exception {
        club.enroll("M1", "A1");
        club.enroll("M2", "A1");   // capacity is 2

        ActivityFullException e = assertThrows(ActivityFullException.class, () -> club.enroll("M3", "A1"));

        assertAll("full activity",
                () -> assertEquals("Activity 'Morning Swim' is full (capacity 2)", e.getMessage()),
                () -> assertFalse(morningSwim.hasParticipant(amr)),
                () -> assertEquals(2, club.getEnrollments().size()));
    }

    @Test
    @DisplayName("the same member cannot be enrolled twice in the same activity")
    void enrollTwiceThrows() throws Exception {
        club.enroll("M1", "A1");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> club.enroll("M1", "A1"));
        assertEquals("Omar Samir is already enrolled in Morning Swim", e.getMessage());
    }

    @Test
    @DisplayName("enrolling an unknown member throws before touching the activity")
    void enrollUnknownMemberThrows() {
        assertThrows(MemberNotFoundException.class, () -> club.enroll("M99", "A1"));
        assertEquals(0, morningSwim.getEnrolledCount());
    }

    @Test
    @DisplayName("cancelling frees the place and keeps the enrollment as inactive")
    void cancelFreesPlace() throws Exception {
        club.enroll("M1", "A1");
        club.enroll("M2", "A1");

        club.cancelEnrollment("M1", "A1");

        assertAll("after cancelling",
                () -> assertEquals(1, morningSwim.getEnrolledCount()),
                () -> assertFalse(morningSwim.hasParticipant(omar)),
                () -> assertEquals(2, club.getEnrollments().size()),
                () -> assertFalse(club.getEnrollments().get(0).isActive()));

        club.enroll("M3", "A1");   // the freed place is usable again
        assertEquals(2, morningSwim.getEnrolledCount());
    }

    @Test
    @DisplayName("cancelling twice is harmless and an unknown activity id is ignored")
    void cancelIsIdempotent() throws Exception {
        club.enroll("M1", "A1");

        club.cancelEnrollment("M1", "A1");
        club.cancelEnrollment("M1", "A1");
        club.cancelEnrollment("M1", "A404");

        assertAll("idempotent cancel",
                () -> assertEquals(0, morningSwim.getEnrolledCount()),
                () -> assertEquals(1, club.getEnrollments().size()),
                () -> assertFalse(club.getEnrollments().get(0).isActive()));
    }

    // --------------------------------------------------------------- payments

    @Test
    @DisplayName("the monthly payment follows the membership type")
    void membershipPaymentFollowsType() throws Exception {
        assertAll("monthly fees",
                () -> assertEquals(300.0, club.payMembership("M1").getAmount(), 0.001),
                () -> assertEquals(600.0, club.payMembership("M2").getAmount(), 0.001),
                () -> assertEquals(200.0, club.payMembership("M3").getAmount(), 0.001),
                () -> assertEquals(1100.0, club.totalRevenue(), 0.001));
    }

    @Test
    @DisplayName("payment history holds only that member's payments")
    void paymentHistoryIsPerMember() throws Exception {
        club.enroll("M1", "A1");          // 100 for a Standard member
        club.payMembership("M1");
        club.payMembership("M2");

        List<Payment> history = club.getPaymentHistory("M1");

        assertAll("history",
                () -> assertEquals(2, history.size()),
                () -> assertEquals(1000.0, club.totalRevenue(), 0.001),   // 100 + 300 for M1, 600 for M2
                () -> assertTrue(history.get(0).getMember().equals(omar)),
                () -> assertThrows(MemberNotFoundException.class, () -> club.getPaymentHistory("M404")));
    }

    // ---------------------------------------------------------------- reports

    @Test
    @DisplayName("members per type is grouped and sorted by type name")
    void membersPerTypeIsGrouped() {
        assertEquals(Arrays.asList("Premium", "Standard", "Student"),
                new ArrayList<>(club.membersPerType().keySet()));
        assertEquals(Integer.valueOf(1), club.membersPerType().get("Standard"));
    }

    @Test
    @DisplayName("the collections handed out cannot be modified from outside")
    void collectionsAreReadOnly() {
        assertAll("unmodifiable views",
                () -> assertThrows(UnsupportedOperationException.class, () -> club.getMembers().clear()),
                () -> assertThrows(UnsupportedOperationException.class, () -> club.getCoaches().clear()),
                () -> assertThrows(UnsupportedOperationException.class, () -> club.getActivities().clear()),
                () -> assertThrows(UnsupportedOperationException.class, () -> club.getEnrollments().clear()),
                () -> assertThrows(UnsupportedOperationException.class, () -> club.getPayments().clear()));
    }

    // ----------------------------------------------------------------- sort

    @Test
    @DisplayName("activities sort by day, then start time, then fee")
    void sortsNaturally() {
        assertEquals(Arrays.asList("A1", "A2", "A3", "A5", "A4"), ids(club.getActivitiesSorted()));
    }

    @Test
    @DisplayName("activities sort by fee with the generic comparator")
    void sortsByFee() {
        assertEquals(Arrays.asList("A5", "A2", "A1", "A3", "A4"), ids(club.getActivitiesSorted(Sorter.BY_FEE)));
    }

    @Test
    @DisplayName("activities sort by name with the generic comparator")
    void sortsByName() {
        assertEquals(Arrays.asList("A2", "A5", "A1", "A3", "A4"), ids(club.getActivitiesSorted(Sorter.BY_NAME)));
    }

    @Test
    @DisplayName("sorting returns a copy, the manager keeps its own order")
    void sortingDoesNotTouchTheManager() {
        club.getActivitiesSorted(Sorter.BY_FEE);
        assertEquals(Arrays.asList("A1", "A2", "A3", "A4", "A5"), ids(new ArrayList<>(club.getActivities())));
    }
}
