import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ScheduleTest {
    private static final int TICKS = 4;

    // Independent reference for the small input domain. Never sort or compare intervals.
    private static boolean occupiedTwice(List<Schedule.Session> sessions) {
        for (int tick = 0; tick < TICKS; tick++) {
            boolean a = false, b = false;
            for (Schedule.Session session : sessions) {
                if (tick < session.start || tick >= session.end) continue;
                if ("A".equals(session.resource)) {
                    if (a) return true;
                    a = true;
                } else {
                    if (b) return true;
                    b = true;
                }
            }
        }
        return false;
    }

    private static int compare(List<Schedule.Session> rows) {
        List<Schedule.Session> input = List.copyOf(rows);
        Optional<Schedule.Conflict> pair = Schedule.firstConflict(input);
        if (occupiedTwice(input) != pair.isPresent()) throw new AssertionError("Occupancy mismatch");
        pair.ifPresent(hit -> {
            Schedule.Session a = input.get(hit.first), b = input.get(hit.second);
            if (hit.first == hit.second || !a.resource.equals(b.resource) ||
                    a.start > b.start || a.end <= b.start) throw new AssertionError("Bad witness");
        });
        int count = 1;
        if (rows.size() < 4) {
            for (String room : List.of("A", "B")) {
                for (int start = 0; start < TICKS; start++) {
                    for (int end = start + 1; end <= TICKS; end++) {
                        rows.add(new Schedule.Session(room, start, end));
                        count += compare(rows);
                        rows.remove(rows.size() - 1);
                    }
                }
            }
        }
        return count;
    }

    private static void invalid(String id, long start, long end) {
        try {
            new Schedule.Session(id, start, end);
            throw new AssertionError("Accepted invalid session");
        } catch (IllegalArgumentException expected) {
            // A broken interval must fail before it enters the calendar.
        }
    }

    public static void main(String[] args) {
        invalid(" ", 1, 2);
        invalid("A", 5, 5);
        invalid("A", 6, 5);
        Schedule.Session late = new Schedule.Session("A", 0, Long.MAX_VALUE);
        Schedule.Session early = new Schedule.Session("A", Long.MIN_VALUE, 0);
        if (Schedule.firstConflict(List.of(late, early)).isPresent()) throw new AssertionError("Adjacent");
        Schedule.Conflict hit = Schedule.firstConflict(List.of(late, early, early)).orElseThrow();
        if (hit.first != 1 || hit.second != 2) throw new AssertionError("Input order");
        int count = compare(new ArrayList<>());
        if (count != 168421) throw new AssertionError("Incomplete enumeration");
        System.out.println("Passed " + count + " schedules plus boundary checks");
    }
}
