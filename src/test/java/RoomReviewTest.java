import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public final class RoomReviewTest {
    private static final String FIRST = "A\tBirch\t2026-09-18T07:00:00Z\t60";
    private static final String NEXT = "B\tBirch\t2026-09-18T08:00:00Z\t60";
    private static final String[] ASK = {"Birch", "2026-09-18T08:00:00Z", "60"};

    private static List<String> rows(String... bookings) {
        List<String> result = new ArrayList<>(List.of("revision\t12", "booking_id\troom\tstart_utc\tminutes"));
        result.addAll(List.of(bookings));
        return result;
    }

    private static void expect(List<String> data, String[] ask, int code, String fragment) {
        ByteArrayOutputStream output = new ByteArrayOutputStream(), errors = new ByteArrayOutputStream();
        int status;
        try {
            status = RoomReview.review(data, ask, new PrintStream(output), new PrintStream(errors));
        } catch (IllegalArgumentException e) {
            if (code == 2 && output.size() == 0 && e.getMessage().contains(fragment)) return;
            throw e;
        }
        String report = code == 0 ? output.toString() : errors.toString();
        if (code != status || !report.contains(fragment) || (code != 0 && output.size() != 0)) {
            throw new AssertionError(status + " " + report);
        }
    }

    public static void main(String[] args) {
        expect(rows(NEXT, FIRST), new String[0], 0, "No overlaps in 2 bookings");
        expect(rows(FIRST), ASK, 0, "12\tBirch\t2026-09-18T08:00:00Z\t60\ttrue");
        expect(rows(FIRST, NEXT), ASK, 0, "\tfalse");
        expect(rows(FIRST, NEXT.replace("Birch", "Cedar")), ASK, 0, "\ttrue");
        expect(rows(NEXT, FIRST.replace("60", "90")), ASK, 1,
                "A (line 4) and B (line 3) overlap from 2026-09-18T08:00:00Z to 2026-09-18T08:30:00Z");
        expect(rows("C\tCedar\t2026-09-18T23:30:00Z\t90", "D\tCedar\t2026-09-19T00:15:00Z\t15"),
                ASK, 1, "to 2026-09-19T00:30:00Z");
        expect(rows(FIRST, FIRST), ASK, 2, "repeats booking");
        expect(rows(FIRST.replace("Birch", "Cedar")), ASK, 2, "absent");
        expect(rows(FIRST.replace("09-18", "02-30")), ASK, 2, "invalid date");
        expect(rows(FIRST.replace("07:00", "24:00")), ASK, 2, "invalid date");
        expect(rows(FIRST.replace("Z", "")), ASK, 2, "UTC");
        expect(rows(FIRST.replace("60", "0")), ASK, 2, "duration");
        expect(rows(FIRST.replace("60", "1441")), ASK, 2, "duration");
        expect(rows(), ASK, 2, "at least one");
        List<String> unsafe = rows(FIRST);
        unsafe.set(0, "revision\t9007199254740992");
        expect(unsafe, ASK, 2, "safe integer");
        System.out.println("Passed 15 snapshot checks");
    }
}
