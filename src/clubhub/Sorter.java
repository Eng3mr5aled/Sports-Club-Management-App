package clubhub;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** [S5] Generic merge sort utility (stable). Used for lists of SportsActivity. */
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

    public static final Comparator<SportsActivity> BY_FEE = Comparator.comparingDouble(SportsActivity::getBaseFee);
    public static final Comparator<SportsActivity> BY_NAME = Comparator.comparing(a -> a.getName().toLowerCase());
}
