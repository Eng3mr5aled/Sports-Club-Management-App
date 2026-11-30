package clubhub;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** [S4] Abstract payment made by a member. */
public abstract class Payment implements Payable {
    private static int counter = 1000;
    private final String id;
    private final Member member;
    private final double amount;
    private boolean paid;
    private LocalDateTime paidAt;

    protected Payment(Member member, double amount) {
        if (member == null) throw new IllegalArgumentException("Payment needs a member");
        this.id = "PAY" + (++counter);
        this.member = member;
        this.amount = amount;
    }

    public abstract String getDescription();

    @Override public void processPayment() throws InvalidPaymentException {
        if (paid) throw new InvalidPaymentException("Payment " + id + " is already paid");
        if (amount <= 0) throw new InvalidPaymentException("Invalid amount: " + amount);
        paid = true;
        paidAt = LocalDateTime.now();
    }

    @Override public String getReceipt() {
        return "RECEIPT " + id + " | " + member.getName() + " | " + getDescription()
                + String.format(" | %.2f | ", amount)
                + (paid ? "PAID " + paidAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "UNPAID");
    }

    public String getId() { return id; }
    public Member getMember() { return member; }
    @Override public double getAmount() { return amount; }
    @Override public boolean isPaid() { return paid; }
    @Override public String toString() { return getReceipt(); }
}
