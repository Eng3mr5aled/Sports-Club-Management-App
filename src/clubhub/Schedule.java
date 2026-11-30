package clubhub;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** [S3] Weekly time slot: day, start, end and venue. */
public class Schedule {
    private final DayOfWeek day;
    private final LocalTime start;
    private final LocalTime end;
    private final String venue;

    public Schedule(DayOfWeek day, LocalTime start, LocalTime end, String venue) {
        if (day == null || start == null || end == null || venue == null || venue.trim().isEmpty())
            throw new IllegalArgumentException("Schedule needs day, start, end and venue");
        if (!end.isAfter(start))
            throw new IllegalArgumentException("End time must be after start time");
        this.day = day; this.start = start; this.end = end; this.venue = venue;
    }

    public DayOfWeek getDay() { return day; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public String getVenue() { return venue; }

    public double getDurationHours() {
        return (end.toSecondOfDay() - start.toSecondOfDay()) / 3600.0;
    }

    /** Same day and the time ranges intersect. */
    public boolean overlaps(Schedule o) {
        return day == o.day && start.isBefore(o.end) && o.start.isBefore(end);
    }

    @Override public String toString() {
        return day + " " + start + "-" + end + " @ " + venue;
    }
}
