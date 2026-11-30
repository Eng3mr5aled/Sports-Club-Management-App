package clubhub;

/** [S4] Payment for an activity: amount = activity.calculateFee(member). */
public class ActivityPayment extends Payment {
    private final SportsActivity activity;

    public ActivityPayment(Member member, SportsActivity activity) {
        super(member, activity.calculateFee(member));
        this.activity = activity;
    }
    public SportsActivity getActivity() { return activity; }
    @Override public String getDescription() { return activity.getActivityType() + ": " + activity.getName(); }
}
