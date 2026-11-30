package clubhub;

/** [S3] Interface for anything that happens at a scheduled time with a coach. */
public interface Schedulable {
    Schedule getSchedule();
    Coach getCoach();

    /** True if both items overlap in time and share the same coach or the same venue. */
    default boolean conflictsWith(Schedulable other) {
        if (other == null || other == this) return false;
        if (!getSchedule().overlaps(other.getSchedule())) return false;
        boolean sameCoach = getCoach() != null && getCoach().equals(other.getCoach());
        boolean sameVenue = getSchedule().getVenue().equalsIgnoreCase(other.getSchedule().getVenue());
        return sameCoach || sameVenue;
    }
}
