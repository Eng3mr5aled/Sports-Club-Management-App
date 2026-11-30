package clubhub;

/** [S2] Standard membership: no discount. */
public class StandardMember extends Member {
    public StandardMember(String id, String name, String phone, String email) {
        super(id, name, phone, email);
    }
    @Override public double getMonthlyFee() { return 300.0; }
    @Override public double getDiscountRate() { return 0.0; }
    @Override public String getMembershipType() { return "Standard"; }
}
