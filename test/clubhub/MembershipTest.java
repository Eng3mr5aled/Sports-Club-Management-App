package clubhub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the people hierarchy: validation, fees, discounts, guest passes. */
@DisplayName("Members - validation, fees and discounts")
class MembershipTest {

    private static StandardMember omar() {
        return new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com");
    }

    private static StudentMember amr() {
        return new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123");
    }

    private static PremiumMember laila() {
        return new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12");
    }

    @Test
    @DisplayName("each membership type brings its own fee, discount and label")
    void feesAndDiscountsPerType() {
        assertAll("membership types",
                () -> assertEquals(300.0, omar().getMonthlyFee(), 0.001),
                () -> assertEquals(0.0, omar().getDiscountRate(), 0.001),
                () -> assertEquals("Standard", omar().getMembershipType()),
                () -> assertEquals(200.0, amr().getMonthlyFee(), 0.001),
                () -> assertEquals(0.10, amr().getDiscountRate(), 0.001),
                () -> assertEquals("Student", amr().getMembershipType()),
                () -> assertEquals(600.0, laila().getMonthlyFee(), 0.001),
                () -> assertEquals(0.20, laila().getDiscountRate(), 0.001),
                () -> assertEquals("Premium", laila().getMembershipType()));
    }

    @Test
    @DisplayName("student id must be 6 to 10 digits, the edges included")
    void studentIdBoundaries() {
        assertAll("student id",
                () -> assertTrue(StudentMember.isValidStudentId("123456"), "6 digits"),
                () -> assertTrue(StudentMember.isValidStudentId("1234567890"), "10 digits"),
                () -> assertFalse(StudentMember.isValidStudentId("12345"), "5 digits"),
                () -> assertFalse(StudentMember.isValidStudentId("12345678901"), "11 digits"),
                () -> assertFalse(StudentMember.isValidStudentId("12345a")),
                () -> assertFalse(StudentMember.isValidStudentId("")),
                () -> assertFalse(StudentMember.isValidStudentId(null)));
    }

    @Test
    @DisplayName("a bad student id is refused when the member is created")
    void invalidStudentIdIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new StudentMember("M9", "No Id", "01000000000", "s@mail.com", "12345"));
        assertEquals("Invalid student id: 12345 (need 6-10 digits)", e.getMessage());
        assertEquals("20240123", amr().getStudentId());
    }

    @Test
    @DisplayName("a premium member has four guest passes and then none")
    void guestPassesRunOut() {
        PremiumMember p = laila();

        assertAll("guest passes",
                () -> assertTrue(p.useGuestPass()),
                () -> assertTrue(p.useGuestPass()),
                () -> assertTrue(p.useGuestPass()),
                () -> assertTrue(p.useGuestPass()),
                () -> assertFalse(p.useGuestPass(), "the fifth pass is refused"),
                () -> assertEquals(0, p.getGuestPasses()),
                () -> assertEquals("L-12", p.getLockerNumber()));
    }

    @Test
    @DisplayName("the join date is set to the day the member is created")
    void joinDateIsToday() {
        assertEquals(LocalDate.now(), omar().getJoinDate());
    }

    @Test
    @DisplayName("phone numbers must be 8 to 15 digits with an optional plus")
    void phoneValidation() {
        assertAll("phone",
                () -> assertDoesNotThrow(() -> new StandardMember("M9", "X", "12345678", "x@mail.com")),
                () -> assertDoesNotThrow(() -> new StandardMember("M9", "X", "123456789012345", "x@mail.com")),
                () -> assertDoesNotThrow(() -> new StandardMember("M9", "X", "+2012345678901", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "1234567", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "1234567890123456", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "010ABC1234", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", null, "x@mail.com")),
                () -> assertEquals("01011112222", omar().getPhone()));
    }

    @Test
    @DisplayName("phone and e-mail can be changed later, with the same validation")
    void contactDetailsCanBeChanged() {
        StandardMember m = omar();

        m.setPhone("+201000000000");
        m.setEmail("omar.samir@club.co.uk");

        assertAll("contact details",
                () -> assertEquals("+201000000000", m.getPhone()),
                () -> assertEquals("omar.samir@club.co.uk", m.getEmail()),
                () -> assertThrows(IllegalArgumentException.class, () -> m.setPhone("12")),
                () -> assertThrows(IllegalArgumentException.class, () -> m.setEmail("bad@mail")),
                () -> assertEquals("+201000000000", m.getPhone(), "a rejected change leaves the old value"));
    }

    @Test
    @DisplayName("e-mail needs a name, an @ and a dot")
    void emailValidation() {
        assertAll("e-mail",
                () -> assertDoesNotThrow(() -> new StandardMember("M9", "X", "01000000000", "first.last+tag@club.co.uk")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "01000000000", "x@y")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "01000000000", "no-at-sign.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "X", "01000000000", null)));
    }

    @Test
    @DisplayName("id and name are required, and a name cannot be blanked out later")
    void idAndNameAreRequired() {
        StandardMember m = omar();

        assertAll("id and name",
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("", "X", "01000000000", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new StandardMember("M9", "   ", "01000000000", "x@mail.com")),
                () -> assertThrows(IllegalArgumentException.class, () -> m.setName("  ")),
                () -> assertEquals("Omar Samir", m.getName()));
    }

    @Test
    @DisplayName("two people are the same person when they share the id")
    void equalityIsById() {
        StandardMember sameIdOtherName = new StandardMember("M1", "Another Omar", "01099999999", "o2@mail.com");

        assertAll("equality",
                () -> assertEquals(omar(), sameIdOtherName),
                () -> assertEquals(omar().hashCode(), sameIdOtherName.hashCode()),
                () -> assertNotEquals(omar(), new StandardMember("M7", "Omar Samir", "01011112222", "omar@mail.com")),
                () -> assertNotEquals(omar(), null));
    }

    @Test
    @DisplayName("toString shows the type, the fee and the discount")
    void toStringShowsMembershipDetails() {
        assertEquals("Standard member M1 - Omar Samir (monthly 300.00, discount 0%)", omar().toString());
        assertEquals("Member", omar().getRole());
    }

    @Test
    @DisplayName("a coach needs a positive hourly rate")
    void coachRateMustBePositive() {
        assertAll("coach rate",
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Coach("C9", "X", "01000000000", "x@mail.com", "Yoga", 0)),
                () -> assertEquals(150.0,
                        new Coach("C9", "X", "01000000000", "x@mail.com", "Yoga", 150).getHourlyRate(), 0.001),
                () -> assertEquals("Coach", new Coach("C9", "X", "01000000000", "x@mail.com", "Yoga", 150).getRole()),
                () -> assertEquals("Yoga", new Coach("C9", "X", "01000000000", "x@mail.com", "Yoga", 150).getSpecialty()));
    }
}
