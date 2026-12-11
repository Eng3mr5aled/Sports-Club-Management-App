package clubhub;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** [S1] Abstract sports activity. Polymorphic fee, Comparable, Schedulable, Timestamped. */
public abstract class SportsActivity implements Comparable<SportsActivity>, Schedulable, Timestamped {
    private final String id;
    private final String name;
    private final Coach coach;
    private final Schedule schedule;
    private final int capacity;
    private final double baseFee;
    private final List<Member> participants = new ArrayList<>();
    private LocalDateTime lastModified;

    protected SportsActivity(String id, String name, Coach coach, Schedule schedule, int capacity, double baseFee) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        if (baseFee < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.id = id; this.name = name; this.coach = coach;
        this.schedule = schedule; this.capacity = capacity; this.baseFee = baseFee;
        this.lastModified = LocalDateTime.now();
    }

    /** Fee this member pays: depends on the activity type AND the membership discount. */
    public abstract double calculateFee(Member member);
    public abstract String getActivityType();

    public boolean isFull() { return participants.size() >= capacity; }

    public void addParticipant(Member m) throws ActivityFullException {
        if (isFull()) throw new ActivityFullException(name, capacity);
        if (!participants.contains(m)) {
            participants.add(m);
            this.lastModified = LocalDateTime.now();
        }
    }
    public void removeParticipant(Member m) {
        if (participants.remove(m)) {
            this.lastModified = LocalDateTime.now();
        }
    }
    public boolean hasParticipant(Member m) { return participants.contains(m); }
    public List<Member> getParticipants() { return Collections.unmodifiableList(participants); }

    public String getId() { return id; }
    public String getName() { return name; }
    @Override public Coach getCoach() { return coach; }
    @Override public Schedule getSchedule() { return schedule; }
    public int getCapacity() { return capacity; }
    public double getBaseFee() { return baseFee; }
    public int getEnrolledCount() { return participants.size(); }
    @Override public LocalDateTime getLastModified() { return lastModified; }

    public void setLastModified(LocalDateTime lastModified) {
        if (lastModified == null) throw new IllegalArgumentException("Last modified date is required");
        this.lastModified = lastModified;
    }

    /** Start time of day first (Mon..Sun, then time), then fee. */
    @Override public int compareTo(SportsActivity o) {
        int c = schedule.getDay().compareTo(o.schedule.getDay());
        if (c == 0) c = schedule.getStart().compareTo(o.schedule.getStart());
        if (c == 0) c = Double.compare(baseFee, o.baseFee);
        return c;
    }

    @Override public String toString() {
        return String.format("[%s] %s %s | %s | coach %s | %d/%d | base %.2f",
                getActivityType(), id, name, schedule, coach.getName(), participants.size(), capacity, baseFee);
    }
}
