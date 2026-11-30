package clubhub;

import java.time.LocalDate;

/** [S4] Link between a member and an activity. */
public class Enrollment {
    private final Member member;
    private final SportsActivity activity;
    private final LocalDate date = LocalDate.now();
    private boolean active = true;

    public Enrollment(Member member, SportsActivity activity) {
        this.member = member; this.activity = activity;
    }

    /** Cancels the enrollment and frees the place in the activity. */
    public void cancel() {
        if (!active) return;
        active = false;
        activity.removeParticipant(member);
    }

    public Member getMember() { return member; }
    public SportsActivity getActivity() { return activity; }
    public LocalDate getDate() { return date; }
    public boolean isActive() { return active; }
    @Override public String toString() {
        return member.getName() + " -> " + activity.getName() + (active ? " (active)" : " (cancelled)");
    }
}
