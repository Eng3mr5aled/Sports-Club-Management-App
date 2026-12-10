package clubhub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the link between a member and an activity, and what cancelling it does. */
@DisplayName("Enrollment - activation and cancellation")
class EnrollmentTest {

    private ClubManager club;
    private StandardMember omar;
    private StudentMember amr;
    private PremiumMember laila;
    private GroupClass swim;

    @BeforeEach
    void setUp() throws Exception {
        club = new ClubManager();
        Coach sara = new Coach("C2", "Sara Nabil", "01122334455", "sara@clubpulse.com", "Swimming", 200);
        club.addCoach(sara);

        omar = new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com");
        amr = new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123");
        laila = new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12");
        club.addMember(omar);
        club.addMember(amr);
        club.addMember(laila);

        swim = new GroupClass("A1", "Morning Swim", sara,
                new Schedule(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Pool"), 2, 100);
        club.addActivity(swim);
    }

    @Test
    @DisplayName("a new enrollment is active and dated today")
    void newEnrollmentIsActive() throws Exception {
        Enrollment e = club.enroll("M1", "A1");

        assertAll("new enrollment",
                () -> assertTrue(e.isActive()),
                () -> assertEquals(LocalDate.now(), e.getDate()),
                () -> assertEquals("Omar Samir -> Morning Swim (active)", e.toString()));
    }

    @Test
    @DisplayName("cancelling frees the place inside the activity")
    void cancelFreesThePlace() throws Exception {
        Enrollment e = club.enroll("M1", "A1");

        e.cancel();

        assertAll("after cancel",
                () -> assertFalse(e.isActive()),
                () -> assertFalse(swim.hasParticipant(omar)),
                () -> assertEquals(0, swim.getEnrolledCount()),
                () -> assertEquals("Omar Samir -> Morning Swim (cancelled)", e.toString()));
    }

    @Test
    @DisplayName("cancelling twice is harmless")
    void cancelTwiceIsHarmless() throws Exception {
        Enrollment e = club.enroll("M1", "A1");
        e.cancel();

        assertDoesNotThrow(e::cancel);
        assertFalse(e.isActive());
        assertEquals(0, swim.getEnrolledCount());
    }

    @Test
    @DisplayName("a cancelled enrollment lets somebody else take the place")
    void cancelLetsSomeoneElseIn() throws Exception {
        Enrollment first = club.enroll("M1", "A1");
        club.enroll("M3", "A1");
        assertTrue(swim.isFull());

        first.cancel();
        club.enroll("M2", "A1");

        assertAll("seat reused",
                () -> assertEquals(2, swim.getEnrolledCount()),
                () -> assertTrue(swim.hasParticipant(laila)),
                () -> assertFalse(swim.hasParticipant(omar)),
                () -> assertEquals(3, club.getEnrollments().size()));
    }

    @Test
    @DisplayName("cancelling does not refund the activity payment already recorded")
    void cancelKeepsThePayment() throws Exception {
        club.enroll("M1", "A1");
        double revenueBefore = club.totalRevenue();

        club.cancelEnrollment("M1", "A1");

        assertEquals(revenueBefore, club.totalRevenue(), 0.001);
        assertEquals(1, club.getPayments().size());
    }
}
