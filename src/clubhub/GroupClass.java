package clubhub;

/** [S1] Group class: base fee minus the full membership discount. */
public class GroupClass extends SportsActivity {
    public GroupClass(String id, String name, Coach coach, Schedule schedule, int capacity, double baseFee) {
        super(id, name, coach, schedule, capacity, baseFee);
    }
    @Override public double calculateFee(Member m) { return getBaseFee() * (1 - m.getDiscountRate()); }
    @Override public String getActivityType() { return "Group Class"; }
}
