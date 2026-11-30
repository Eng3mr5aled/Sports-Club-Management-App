package clubhub;

/** [S1] Thrown when an activity has reached its capacity. */
public class ActivityFullException extends ClubException {
    public ActivityFullException(String activityName, int capacity) {
        super("Activity '" + activityName + "' is full (capacity " + capacity + ")");
    }
}
