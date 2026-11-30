package clubhub;

/** [S2] Thrown when a member lookup fails. */
public class MemberNotFoundException extends ClubException {
    public MemberNotFoundException(String id) {
        super("No member found with id '" + id + "'");
    }
}
