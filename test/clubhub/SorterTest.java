package clubhub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the generic merge sort used across activities, members, coaches, and payments. */
@DisplayName("Sorter - generic sort, comparators and stability")
class SorterTest {

    private static Coach coach(String id) {
        return new Coach(id, "Coach " + id, "01012345678", "coach@clubpulse.com", "General", 100);
    }

    private static GroupClass activity(String id, String name, int hour, double fee) {
        return new GroupClass(id, name, coach("C-" + id),
                new Schedule(DayOfWeek.MONDAY, LocalTime.of(hour, 0), LocalTime.of(hour + 1, 0), "Venue " + id),
                5, fee);
    }

    private static List<String> ids(List<SportsActivity> activities) {
        List<String> result = new ArrayList<>();
        for (SportsActivity a : activities) result.add(a.getId());
        return result;
    }

    @Test
    @DisplayName("an empty list is left alone")
    void emptyList() {
        List<String> list = new ArrayList<>();
        assertDoesNotThrow(() -> Sorter.sort(list));
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("a single element needs no sorting")
    void singleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        Sorter.sort(list);
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    @DisplayName("the plain sort uses the natural order of the elements")
    void sortsByNaturalOrder() {
        List<String> list = new ArrayList<>(Arrays.asList("charlie", "alpha", "bravo"));

        Sorter.sort(list);

        assertEquals(Arrays.asList("alpha", "bravo", "charlie"), list);
    }

    @Test
    @DisplayName("activities sort by their natural order (day, start, fee)")
    void sortsActivitiesNaturally() {
        List<SportsActivity> list = new ArrayList<>(Arrays.asList(
                activity("A3", "Late", 17, 100),
                activity("A1", "Early", 9, 100),
                activity("A2", "Cheap", 9, 50)));

        Sorter.sort(list);

        assertEquals(Arrays.asList("A2", "A1", "A3"), ids(list));
    }

    @Test
    @DisplayName("the fee comparator sorts by base fee")
    void sortsByFee() {
        List<SportsActivity> list = new ArrayList<>(Arrays.asList(
                activity("A1", "One", 9, 100),
                activity("A2", "Two", 10, 50),
                activity("A3", "Three", 11, 75)));

        Sorter.sort(list, Sorter.BY_FEE);

        assertEquals(Arrays.asList("A2", "A3", "A1"), ids(list));
    }

    @Test
    @DisplayName("the name comparator ignores case")
    void sortsByNameIgnoringCase() {
        List<SportsActivity> list = new ArrayList<>(Arrays.asList(
                activity("A1", "zumba", 9, 100),
                activity("A2", "Aqua", 10, 100),
                activity("A3", "Boxing", 11, 100)));

        Sorter.sort(list, Sorter.BY_NAME);

        assertEquals(Arrays.asList("A2", "A3", "A1"), ids(list));
    }

    @Test
    @DisplayName("activities sort by date modified newest first and oldest first")
    void sortsActivitiesByDateModified() {
        LocalDateTime now = LocalDateTime.now();
        SportsActivity a1 = activity("A1", "Oldest", 9, 100);
        SportsActivity a2 = activity("A2", "Middle", 10, 100);
        SportsActivity a3 = activity("A3", "Newest", 11, 100);
        a1.setLastModified(now.minusDays(3));
        a2.setLastModified(now.minusDays(1));
        a3.setLastModified(now);

        List<SportsActivity> list = new ArrayList<>(Arrays.asList(a1, a3, a2));
        Sorter.sort(list, Sorter.BY_DATE_MODIFIED);
        assertEquals(Arrays.asList("A3", "A2", "A1"), ids(list));

        Sorter.sort(list, Sorter.BY_DATE_MODIFIED_ASC);
        assertEquals(Arrays.asList("A1", "A2", "A3"), ids(list));
    }

    @Test
    @DisplayName("members and coaches sort polymorphically by name and date modified")
    void sortsPeopleByNameAndDateModified() {
        LocalDateTime now = LocalDateTime.now();
        Member m1 = new StandardMember("M1", "Ziad", "01011112222", "ziad@mail.com");
        Member m2 = new PremiumMember("M2", "Amira", "01233334444", "amira@mail.com", "L-1");
        m1.setLastModified(now.minusHours(5));
        m2.setLastModified(now);

        List<Person> people = new ArrayList<>(Arrays.asList(m1, m2));
        Sorter.sort(people, Sorter.PERSON_BY_NAME);
        assertEquals("M2", people.get(0).getId());

        Sorter.sort(people, Sorter.PERSON_BY_DATE_MODIFIED);
        assertEquals("M2", people.get(0).getId());
    }

    @Test
    @DisplayName("equal keys keep the order they had before sorting")
    void sortIsStable() {
        List<SportsActivity> list = new ArrayList<>(Arrays.asList(
                activity("A1", "First", 9, 100),
                activity("A2", "Second", 9, 100),
                activity("A3", "Third", 9, 100)));

        Sorter.sort(list);

        assertEquals(Arrays.asList("A1", "A2", "A3"), ids(list));
    }

    @Test
    @DisplayName("the list passed in is sorted in place, not replaced")
    void sortsInPlace() {
        List<SportsActivity> list = new ArrayList<>(Arrays.asList(
                activity("A2", "Late", 17, 100),
                activity("A1", "Early", 9, 100)));
        List<SportsActivity> sameInstance = list;

        Sorter.sort(list);

        assertAll("in place",
                () -> assertSame(sameInstance, list),
                () -> assertEquals(Arrays.asList("A1", "A2"), ids(list)));
    }
}
