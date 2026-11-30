package clubhub;

/** [S1] Tournament: entry fee, only half the membership discount applies, plus a flat insurance fee. */
public class Tournament extends SportsActivity {
    public static final double INSURANCE = 25.0;

    public Tournament(String id, String name, Coach coach, Schedule schedule, int capacity, double entryFee) {
        super(id, name, coach, schedule, capacity, entryFee);
    }
    @Override public double calculateFee(Member m) {
        return getBaseFee() * (1 - m.getDiscountRate() / 2) + INSURANCE;
    }
    @Override public String getActivityType() { return "Tournament"; }
}
