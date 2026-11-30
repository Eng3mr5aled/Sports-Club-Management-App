package pulsearena;

import java.util.Collection;
import java.util.function.Function;

/** Generates the next free id such as A5 or M4. */
public final class Ids {
    private Ids() {}
    public static <T> String next(String prefix, Collection<T> existing, Function<T, String> idOf) {
        int n = existing.size() + 1;
        while (true) {
            String id = prefix + n;
            boolean used = false;
            for (T t : existing) if (idOf.apply(t).equals(id)) { used = true; break; }
            if (!used) return id;
            n++;
        }
    }
}
