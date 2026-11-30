package clubhub;

/** [S3] Thrown when two activities overlap for the same coach or the same venue. */
public class ScheduleConflictException extends ClubException {
    public ScheduleConflictException(String message) { super(message); }
}
