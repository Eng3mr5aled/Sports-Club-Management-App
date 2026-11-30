package clubhub;

/** [S2] Premium membership: 20% discount, guest passes and a locker. */
public class PremiumMember extends Member {
    private int guestPasses = 4;
    private final String lockerNumber;

    public PremiumMember(String id, String name, String phone, String email, String lockerNumber) {
        super(id, name, phone, email);
        this.lockerNumber = lockerNumber;
    }
    @Override public double getMonthlyFee() { return 600.0; }
    @Override public double getDiscountRate() { return 0.20; }
    @Override public String getMembershipType() { return "Premium"; }

    public int getGuestPasses() { return guestPasses; }
    public String getLockerNumber() { return lockerNumber; }

    /** Uses one guest pass; returns false if none left. */
    public boolean useGuestPass() {
        if (guestPasses == 0) return false;
        guestPasses--;
        return true;
    }
}
