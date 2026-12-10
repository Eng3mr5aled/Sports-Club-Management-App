package clubhub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the payment hierarchy: amounts, the paid flag, the receipt and the invalid paths. */
@DisplayName("Payments - amounts, receipts and the invalid paths")
class PaymentTest {

    private static Coach ali() {
        return new Coach("C1", "Ali Hassan", "01012345678", "ali@clubpulse.com", "Football", 150);
    }

    private static Schedule slot() {
        return new Schedule(DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(11, 0), "Gym");
    }

    private static StandardMember omar() {
        return new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com");
    }

    private static GroupClass groupClass(double fee) {
        return new GroupClass("A1", "Morning Swim", ali(), slot(), 5, fee);
    }

    @Test
    @DisplayName("the monthly payment takes its amount from the membership type")
    void membershipPaymentAmounts() {
        MembershipPayment standard = new MembershipPayment(omar());
        MembershipPayment student = new MembershipPayment(
                new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123"));
        MembershipPayment premium = new MembershipPayment(
                new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12"));

        assertAll("membership payments",
                () -> assertEquals(300.0, standard.getAmount(), 0.001),
                () -> assertEquals(200.0, student.getAmount(), 0.001),
                () -> assertEquals(600.0, premium.getAmount(), 0.001),
                () -> assertEquals("Standard monthly membership", standard.getDescription()),
                () -> assertEquals("Premium monthly membership", premium.getDescription()));
    }

    @Test
    @DisplayName("an activity payment takes the amount from the activity fee for that member")
    void activityPaymentAmount() {
        StandardMember member = omar();
        ActivityPayment payment = new ActivityPayment(member, groupClass(100));

        assertAll("activity payment",
                () -> assertEquals(100.0, payment.getAmount(), 0.001),
                () -> assertEquals("Group Class: Morning Swim", payment.getDescription()),
                () -> assertSame(member, payment.getMember()));
    }

    @Test
    @DisplayName("a payment is unpaid until it is processed, then the receipt says PAID")
    void processingMarksPaid() throws Exception {
        MembershipPayment payment = new MembershipPayment(omar());

        assertAll("before paying",
                () -> assertFalse(payment.isPaid()),
                () -> assertTrue(payment.getReceipt().startsWith("RECEIPT "), payment.getReceipt()),
                () -> assertTrue(payment.getReceipt().endsWith("UNPAID"), payment.getReceipt()),
                () -> assertTrue(payment.getReceipt().contains("| 300.00 |"), payment.getReceipt()));

        payment.processPayment();

        assertAll("after paying",
                () -> assertTrue(payment.isPaid()),
                () -> assertTrue(payment.getReceipt().contains("PAID "), payment.getReceipt()),
                () -> assertFalse(payment.getReceipt().contains("UNPAID"), payment.getReceipt()));
    }

    @Test
    @DisplayName("paying the same payment twice throws InvalidPaymentException")
    void payingTwiceThrows() throws Exception {
        MembershipPayment payment = new MembershipPayment(omar());
        payment.processPayment();

        InvalidPaymentException e = assertThrows(InvalidPaymentException.class, payment::processPayment);

        assertAll("already paid",
                () -> assertTrue(e.getMessage().endsWith("is already paid"), e.getMessage()),
                () -> assertTrue(e.getMessage().contains(payment.getId()), e.getMessage()),
                () -> assertTrue(payment.isPaid(), "the first payment still counts"));
    }

    @Test
    @DisplayName("a payment with no amount cannot be processed")
    void zeroAmountCannotBePaid() {
        ActivityPayment free = new ActivityPayment(omar(), groupClass(0));

        InvalidPaymentException e = assertThrows(InvalidPaymentException.class, free::processPayment);

        assertAll("zero amount",
                () -> assertEquals("Invalid amount: 0.0", e.getMessage()),
                () -> assertFalse(free.isPaid()));
    }

    @Test
    @DisplayName("every payment gets its own well-formed id")
    void paymentIdsAreUnique() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            String id = new MembershipPayment(omar()).getId();
            assertTrue(id.matches("PAY\\d{4,}"), "unexpected id format: " + id);
            assertTrue(ids.add(id), "duplicate id: " + id);
        }
    }

    @Test
    @DisplayName("a payment made for an activity with a null member fails fast")
    void paymentWithoutMemberIsRejected() {
        // The fee is calculated before Payment's own null guard, so this surfaces as an NPE.
        assertThrows(NullPointerException.class, () -> new ActivityPayment(null, groupClass(100)));
    }
}
