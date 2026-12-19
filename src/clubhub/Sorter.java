package clubhub;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** [S5] Generic merge sort utility (stable). Used across activities, members, coaches, and payments. */
public final class Sorter {
    private Sorter() { }

    /** Sorts by natural order (Comparable). */
    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        sort(list, Comparator.<T>naturalOrder());
    }

    /** Sorts with the given comparator. */
    public static <T> void sort(List<T> list, Comparator<? super T> cmp) {
        if (list.size() < 2) return;
        List<T> sorted = mergeSort(new ArrayList<>(list), cmp);
        for (int i = 0; i < sorted.size(); i++) list.set(i, sorted.get(i));
    }

    private static <T> List<T> mergeSort(List<T> a, Comparator<? super T> cmp) {
        if (a.size() < 2) return a;
        int mid = a.size() / 2;
        List<T> l = mergeSort(new ArrayList<>(a.subList(0, mid)), cmp);
        List<T> r = mergeSort(new ArrayList<>(a.subList(mid, a.size())), cmp);
        List<T> out = new ArrayList<>(a.size());
        int i = 0, j = 0;
        while (i < l.size() && j < r.size())
            out.add(cmp.compare(l.get(i), r.get(j)) <= 0 ? l.get(i++) : r.get(j++));
        while (i < l.size()) out.add(l.get(i++));
        while (j < r.size()) out.add(r.get(j++));
        return out;
    }

    /** Generic comparator for any Timestamped entity (newest first). */
    public static <T extends Timestamped> Comparator<T> byDateModifiedNewest() {
        return (Comparator<T>) Comparator.comparing(Timestamped::getLastModified).reversed();
    }

    /** Generic comparator for any Timestamped entity (oldest first). */
    public static <T extends Timestamped> Comparator<T> byDateModifiedOldest() {
        return Comparator.comparing(Timestamped::getLastModified);
    }

    // ---- Activity comparators ----
    public static final Comparator<SportsActivity> BY_FEE = Comparator.comparingDouble(SportsActivity::getBaseFee);
    public static final Comparator<SportsActivity> BY_NAME = Comparator.comparing(a -> a.getName().toLowerCase());
    public static final Comparator<SportsActivity> BY_NAME_DESC = BY_NAME.reversed();
    public static final Comparator<SportsActivity> BY_DATE_MODIFIED = byDateModifiedNewest();
    public static final Comparator<SportsActivity> BY_DATE_MODIFIED_ASC = byDateModifiedOldest();

    // ---- Person (Member & Coach) comparators ----
    public static final Comparator<Person> PERSON_BY_NAME = Comparator.comparing(p -> p.getName().toLowerCase());
    public static final Comparator<Person> PERSON_BY_NAME_DESC = PERSON_BY_NAME.reversed();
    public static final Comparator<Person> PERSON_BY_DATE_MODIFIED = byDateModifiedNewest();
    public static final Comparator<Person> PERSON_BY_DATE_MODIFIED_ASC = byDateModifiedOldest();

    // ---- Payment comparators ----
    public static final Comparator<Payment> PAYMENT_BY_NAME = Comparator.comparing(p -> p.getMember().getName().toLowerCase());
    public static final Comparator<Payment> PAYMENT_BY_NAME_DESC = PAYMENT_BY_NAME.reversed();
    public static final Comparator<Payment> PAYMENT_BY_DATE_MODIFIED = byDateModifiedNewest();
    public static final Comparator<Payment> PAYMENT_BY_DATE_MODIFIED_ASC = byDateModifiedOldest();
}
