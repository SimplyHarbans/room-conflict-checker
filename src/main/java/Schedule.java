import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Checks a snapshot of exclusive calendars. All endpoints share one time scale. */
public final class Schedule {
    private Schedule() {}

    public static final class Session {
        public final String resource;
        public final long start;
        public final long end;

        public Session(String resource, long start, long end) {
            if (resource == null || resource.isBlank()) {
                throw new IllegalArgumentException("Resource is required");
            }
            if (start >= end) throw new IllegalArgumentException("End must follow start");
            this.resource = resource;
            this.start = start;
            this.end = end;
        }
    }

    /** Zero-based input indices in chronological order, with ties in input order. */
    public static final class Conflict {
        public final int first;
        public final int second;

        private Conflict(int first, int second) {
            this.first = first;
            this.second = second;
        }
    }

    public static Optional<Conflict> firstConflict(List<Session> sessions) {
        Session[] rows = sessions.toArray(new Session[0]);
        Integer[] order = new Integer[rows.length];
        for (int i = 0; i < rows.length; i++) {
            Objects.requireNonNull(rows[i], "Missing session at row " + i);
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingLong(i -> rows[i].start));

        Map<String, Integer> last = new HashMap<>();
        for (int i : order) {
            Session next = rows[i];
            Integer previous = last.put(next.resource, i);
            // Earlier sessions cannot extend past the previous one without an earlier collision.
            if (previous != null && rows[previous].end > next.start) {
                return Optional.of(new Conflict(previous, i));
            }
        }
        return Optional.empty();
    }
}
