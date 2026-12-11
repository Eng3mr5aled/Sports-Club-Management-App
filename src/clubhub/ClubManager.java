package clubhub;

import java.util.*;

/** [S5] Facade: the single entry point for the whole club (and later the GUI). */
public class ClubManager {
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Coach> coaches = new LinkedHashMap<>();
    private final Map<String, SportsActivity> activities = new LinkedHashMap<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();

    // ---- members & coaches ----
    public void addMember(Member m) {
        if (members.containsKey(m.getId())) throw new IllegalArgumentException("Duplicate member id " + m.getId());
        members.put(m.getId(), m);
    }
    public void addCoach(Coach c) { coaches.put(c.getId(), c); }

    public Member findMember(String id) throws MemberNotFoundException {
        Member m = members.get(id);
        if (m == null) throw new MemberNotFoundException(id);
        return m;
    }
    public List<Member> searchMembers(String text) {
        List<Member> r = new ArrayList<>();
        for (Member m : members.values())
            if (m.getName().toLowerCase().contains(text.toLowerCase())) r.add(m);
        return r;
    }
    public List<Member> getMembersSorted(Comparator<? super Member> cmp) {
        List<Member> l = new ArrayList<>(members.values());
        Sorter.sort(l, cmp);
        return l;
    }
    public List<Coach> getCoachesSorted(Comparator<? super Coach> cmp) {
        List<Coach> l = new ArrayList<>(coaches.values());
        Sorter.sort(l, cmp);
        return l;
    }

    // ---- activities ----
    public void addActivity(SportsActivity a) throws ScheduleConflictException {
        for (SportsActivity other : activities.values())
            if (a.conflictsWith(other))
                throw new ScheduleConflictException("'" + a.getName() + "' (" + a.getSchedule()
                        + ") clashes with '" + other.getName() + "' (" + other.getSchedule() + ")");
        activities.put(a.getId(), a);
    }
    public SportsActivity findActivity(String id) {
        SportsActivity a = activities.get(id);
        if (a == null) throw new IllegalArgumentException("No activity with id " + id);
        return a;
    }
    /** Copy of the activities sorted with the generic Sorter (natural order = start time, then fee). */
    public List<SportsActivity> getActivitiesSorted() {
        List<SportsActivity> l = new ArrayList<>(activities.values());
        Sorter.sort(l);
        return l;
    }
    public List<SportsActivity> getActivitiesSorted(Comparator<? super SportsActivity> cmp) {
        List<SportsActivity> l = new ArrayList<>(activities.values());
        Sorter.sort(l, cmp);
        return l;
    }

    // ---- enrollment & payment ----
    public Enrollment enroll(String memberId, String activityId)
            throws MemberNotFoundException, ActivityFullException, InvalidPaymentException {
        Member m = findMember(memberId);
        SportsActivity a = findActivity(activityId);
        for (Enrollment e : enrollments)
            if (e.isActive() && e.getMember().equals(m) && e.getActivity().equals(a))
                throw new IllegalStateException(m.getName() + " is already enrolled in " + a.getName());
        a.addParticipant(m); // throws ActivityFullException
        Enrollment e = new Enrollment(m, a);
        enrollments.add(e);
        if (a.calculateFee(m) > 0) { // a free activity has nothing to pay
            Payment p = new ActivityPayment(m, a);
            p.processPayment();
            payments.add(p);
        }
        return e;
    }
    public void cancelEnrollment(String memberId, String activityId) throws MemberNotFoundException {
        Member m = findMember(memberId);
        for (Enrollment e : enrollments)
            if (e.isActive() && e.getMember().equals(m) && e.getActivity().getId().equals(activityId)) e.cancel();
    }
    public Payment payMembership(String memberId) throws MemberNotFoundException, InvalidPaymentException {
        Payment p = new MembershipPayment(findMember(memberId));
        p.processPayment();
        payments.add(p);
        return p;
    }
    public List<Payment> getPaymentHistory(String memberId) throws MemberNotFoundException {
        Member m = findMember(memberId);
        List<Payment> r = new ArrayList<>();
        for (Payment p : payments) if (p.getMember().equals(m)) r.add(p);
        return r;
    }
    public List<Payment> getPaymentsSorted(Comparator<? super Payment> cmp) {
        List<Payment> l = new ArrayList<>(payments);
        Sorter.sort(l, cmp);
        return l;
    }

    // ---- reports ----
    public Map<String, Integer> membersPerType() {
        Map<String, Integer> r = new TreeMap<>();
        for (Member m : members.values()) r.merge(m.getMembershipType(), 1, Integer::sum);
        return r;
    }
    public double totalRevenue() {
        double t = 0;
        for (Payment p : payments) if (p.isPaid()) t += p.getAmount();
        return t;
    }

    public Collection<Member> getMembers() { return Collections.unmodifiableCollection(members.values()); }
    public Collection<Coach> getCoaches() { return Collections.unmodifiableCollection(coaches.values()); }
    public Collection<SportsActivity> getActivities() { return Collections.unmodifiableCollection(activities.values()); }
    public List<Enrollment> getEnrollments() { return Collections.unmodifiableList(enrollments); }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
}
