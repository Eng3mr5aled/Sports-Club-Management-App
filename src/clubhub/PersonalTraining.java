package clubhub;

/** [S1] One-to-one session: coach hourly rate x duration, minus the member discount. Capacity 1. */
public class PersonalTraining extends SportsActivity {
    public PersonalTraining(String id, String name, Coach coach, Schedule schedule) {
        super(id, name, coach, schedule, 1, coach.getHourlyRate() * schedule.getDurationHours());
    }
    @Override public double calculateFee(Member m) { return getBaseFee() * (1 - m.getDiscountRate()); }
    @Override public String getActivityType() { return "Personal Training"; }
}
