package clubhub;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/** [S5] Console demo with seed data: polymorphism, generic sort and every custom exception. */
public class Main {
    static Schedule sch(DayOfWeek d, int h1, int h2, String venue) {
        return new Schedule(d, LocalTime.of(h1, 0), LocalTime.of(h2, 0), venue);
    }
    static void title(String t) { System.out.println("\n=== " + t + " ==="); }

    public static void main(String[] args) throws Exception {
        ClubManager club = new ClubManager();

        title("Seed data");
        Coach ali = new Coach("C1", "Ali Hassan", "01012345678", "ali@clubhub.com", "Football", 150);
        Coach sara = new Coach("C2", "Sara Nabil", "01122334455", "sara@clubhub.com", "Swimming", 200);
        Coach mohamed = new Coach("C3", "Mohamed Nabil", "01102233567", "monabil@gmail.com", "Tennis", 250);

        club.addCoach(ali); club.addCoach(sara);club.addCoach(mohamed);

        club.addMember(new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com"));
        club.addMember(new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12"));
        club.addMember(new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123"));

        club.addActivity(new GroupClass("A1", "Morning Swim", sara, sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 2, 100));
        club.addActivity(new GroupClass("A2", "Football Drills", ali, sch(DayOfWeek.MONDAY, 17, 19, "Field 1"), 20, 80));
        club.addActivity(new PersonalTraining("A3", "PT with Ali", ali, sch(DayOfWeek.TUESDAY, 10, 11, "Gym")));
        club.addActivity(new Tournament("A4", "Summer Cup", ali, sch(DayOfWeek.FRIDAY, 15, 18, "Field 2"), 16, 250));
        for (Member m : club.getMembers()) System.out.println(m);
        for (Coach c : club.getCoaches()) System.out.println(c);

        title("Activities sorted (natural: day/start time, then fee)");
        for (SportsActivity a : club.getActivitiesSorted()) System.out.println(a);
        title("Activities sorted by fee");
        for (SportsActivity a : club.getActivitiesSorted(Sorter.BY_FEE)) System.out.println(a);
        title("Activities sorted by name");
        for (SportsActivity a : club.getActivitiesSorted(Sorter.BY_NAME)) System.out.println(a);

        title("Polymorphism: calculateFee(member) per activity type and membership");
        for (SportsActivity a : club.getActivities()) {
            StringBuilder sb = new StringBuilder(String.format("%-18s", a.getName()));
            for (Member m : club.getMembers())
                sb.append(String.format(" | %s: %7.2f", m.getMembershipType(), a.calculateFee(m)));
            System.out.println(sb);
        }

        title("Enrollments and payments");
        club.enroll("M1", "A1");
        club.enroll("M2", "A1");
        club.enroll("M3", "A3");
        club.enroll("M2", "A4");
        club.payMembership("M2");
        for (Member m : club.getMembers())
            for (Payment p : club.getPaymentHistory(m.getId())) System.out.println(p.getReceipt());

        title("Exceptions");
        try { club.enroll("M3", "A1"); }
        catch (ActivityFullException e) { System.out.println("ActivityFullException: " + e.getMessage()); }
        try { club.findMember("M99"); }
        catch (MemberNotFoundException e) { System.out.println("MemberNotFoundException: " + e.getMessage()); }
        try { club.addActivity(new GroupClass("A5", "Aqua Aerobics", sara, sch(DayOfWeek.MONDAY, 9, 11, "Pool 2"), 10, 90)); }
        catch (ScheduleConflictException e) { System.out.println("ScheduleConflictException: " + e.getMessage()); }
        try {
            Payment p = club.getPayments().get(0);
            p.processPayment();
        } catch (InvalidPaymentException e) { System.out.println("InvalidPaymentException: " + e.getMessage()); }
        try { new StandardMember("M9", "Bad Phone", "abc", "x@y.com"); }
        catch (IllegalArgumentException e) { System.out.println("Validation: " + e.getMessage()); }
        try { new StudentMember("M9", "No ID", "01000000000", "s@y.com", "12"); }
        catch (IllegalArgumentException e) { System.out.println("Validation: " + e.getMessage()); }
        try { club.enroll("M99", "A1"); }
        catch (ClubException e) { System.out.println("Caught via base ClubException: " + e.getMessage()); }

        title("Cancel enrollment frees a place");
        club.cancelEnrollment("M1", "A1");
        System.out.println(club.findActivity("A1"));

        title("Search and reports");
        List<Member> found = club.searchMembers("la");
        System.out.println("Search 'la': " + found);
        System.out.println("Members per type: " + club.membersPerType());
        System.out.printf("Total revenue: %.2f%n", club.totalRevenue());
        PremiumMember laila = (PremiumMember) club.findMember("M2");
        System.out.println("Laila guest passes: " + laila.getGuestPasses() + ", locker " + laila.getLockerNumber());
    }
}
