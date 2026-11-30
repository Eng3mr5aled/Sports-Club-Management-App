package clubhub;

/** [S4] Monthly membership fee. */
public class MembershipPayment extends Payment {
    public MembershipPayment(Member member) { super(member, member.getMonthlyFee()); }
    @Override public String getDescription() { return getMember().getMembershipType() + " monthly membership"; }
}
