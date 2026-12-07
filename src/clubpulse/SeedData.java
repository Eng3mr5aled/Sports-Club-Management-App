package clubpulse;

import clubhub.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Demo data so the screens are not empty on first start (same data idea as the Part 1 console demo). */
public final class SeedData {
    private SeedData() {}

    private static Schedule sch(DayOfWeek d, int h1, int h2, String venue) {
        return new Schedule(d, LocalTime.of(h1, 0), LocalTime.of(h2, 0), venue);
    }

    public static void load(ClubManager club) throws Exception {
        Coach ali = new Coach("C1", "Ali Hassan", "01012345678", "ali@clubpulse.com", "Football", 150);
        Coach sara = new Coach("C2", "Sara Nabil", "01122334455", "sara@clubpulse.com", "Swimming", 200);
        Coach nour = new Coach("C3", "Nour Fathy", "01299887766", "nour@clubpulse.com", "Fitness", 120);
        Coach mohamed = new Coach("C4", "Mohamed Nabil", "01102233567", "monabil@gmail.com", "Tennis", 250);
        club.addCoach(ali); club.addCoach(sara); club.addCoach(nour); club.addCoach(mohamed);

        club.addMember(new StandardMember("M1", "Omar Samir", "01011112222", "omar@mail.com"));
        club.addMember(new PremiumMember("M2", "Laila Adel", "01233334444", "laila@mail.com", "L-12"));
        club.addMember(new StudentMember("M3", "Amr Khaled", "01555556666", "amr@mail.com", "20240123"));
        club.addMember(new StudentMember("M4", "Hana Magdy", "01066667777", "hana@mail.com", "20240456"));

        club.addActivity(new GroupClass("A1", "Morning Swim", sara, sch(DayOfWeek.MONDAY, 9, 10, "Pool"), 2, 100));
        club.addActivity(new GroupClass("A2", "Football Drills", ali, sch(DayOfWeek.MONDAY, 17, 19, "Field 1"), 20, 80));
        club.addActivity(new PersonalTraining("A3", "PT with Ali", ali, sch(DayOfWeek.TUESDAY, 10, 11, "Gym")));
        club.addActivity(new GroupClass("A4", "Core and Stretch", nour, sch(DayOfWeek.WEDNESDAY, 18, 19, "Studio"), 12, 70));
        club.addActivity(new Tournament("A5", "Summer Cup", ali, sch(DayOfWeek.FRIDAY, 15, 18, "Field 2"), 16, 250));

        club.enroll("M1", "A1");
        club.enroll("M2", "A1");
        club.enroll("M3", "A3");
        club.enroll("M2", "A5");
        club.enroll("M4", "A4");
        club.payMembership("M2");
        club.payMembership("M3");
    }
}
