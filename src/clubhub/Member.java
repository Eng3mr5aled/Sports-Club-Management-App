package clubhub;

import java.time.LocalDate;

/** [S2] Abstract member; fee and discount depend on the membership type. */
public abstract class Member extends Person {
    private final LocalDate joinDate;

    protected Member(String id, String name, String phone, String email) {
        super(id, name, phone, email);
        this.joinDate = LocalDate.now();
    }

    public abstract double getMonthlyFee();
    /** Discount on activity fees, between 0.0 and 1.0. */
    public abstract double getDiscountRate();
    public abstract String getMembershipType();

    public LocalDate getJoinDate() { return joinDate; }
    @Override public String getRole() { return "Member"; }

    @Override public String toString() {
        return getMembershipType() + " member " + getId() + " - " + getName()
                + String.format(" (monthly %.2f, discount %.0f%%)", getMonthlyFee(), getDiscountRate() * 100);
    }
}
