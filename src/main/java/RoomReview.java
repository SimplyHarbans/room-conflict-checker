import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Review an exclusive-room snapshot or answer a single read-only availability query. */
public final class RoomReview {
    private RoomReview() {}

    private static String id(String value, String where) {
        if (!value.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,63}")) {
            throw new IllegalArgumentException(where + " must be a short ASCII identifier");
        }
        return value;
    }

    private static Schedule.Session slot(String room, String start, String minutes, String where) {
        if (!start.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:00Z")) {
            throw new IllegalArgumentException(where + " requires a UTC time like 2026-09-18T08:00:00Z");
        }
        Instant time;
        try {
            time = Instant.parse(start);
            if (!time.toString().equals(start)) throw new DateTimeException("Normalised timestamp");
        } catch (DateTimeException e) {
            throw new IllegalArgumentException(where + " has an invalid date or time");
        }
        if (!minutes.matches("[1-9][0-9]{0,3}") || Integer.parseInt(minutes) > 1440) {
            throw new IllegalArgumentException(where + " requires a duration of 1 to 1440 minutes");
        }
        long from = time.getEpochSecond();
        return new Schedule.Session(id(room, where + " room"), from, from + 60L * Integer.parseInt(minutes));
    }

    static int review(List<String> lines, String[] query, PrintStream out, PrintStream err) {
        if (lines.size() < 3 || !lines.get(0).matches("revision\t(0|[1-9][0-9]{0,15})") ||
                !lines.get(1).equals("booking_id\troom\tstart_utc\tminutes")) {
            throw new IllegalArgumentException("Expected a revision, a booking header and at least one booking");
        }
        String revision = lines.get(0).substring("revision\t".length());
        if (Long.parseLong(revision) > 9007199254740991L) {
            throw new IllegalArgumentException("Revision is outside the safe integer range");
        }

        List<Schedule.Session> rows = new ArrayList<>();
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 2; i < lines.size(); i++) {
            String[] data = lines.get(i).split("\t", -1);
            String line = "Line " + (i + 1);
            if (data.length != 4) throw new IllegalArgumentException(line + " requires four fields");
            String name = id(data[0], line + " booking");
            if (!seen.add(name)) throw new IllegalArgumentException(line + " repeats booking " + name);
            names.add(name);
            rows.add(slot(data[1], data[2], data[3], line));
        }

        Optional<Schedule.Conflict> clash = Schedule.firstConflict(rows);
        if (clash.isPresent()) {
            int i = clash.get().first, j = clash.get().second;
            Schedule.Session a = rows.get(i), b = rows.get(j);
            err.printf("Review %s. %s (line %d) and %s (line %d) overlap from %s to %s.%n",
                    a.resource, names.get(i), i + 3, names.get(j), j + 3,
                    Instant.ofEpochSecond(b.start), Instant.ofEpochSecond(Math.min(a.end, b.end)));
            return 1;
        }
        if (query.length == 0) {
            out.printf("No overlaps in %d bookings at revision %s.%n", rows.size(), revision);
            return 0;
        }
        if (query.length != 3) throw new IllegalArgumentException("Expected ROOM START_UTC MINUTES");
        Schedule.Session request = slot(query[0], query[1], query[2], "Query");
        if (rows.stream().noneMatch(row -> row.resource.equals(request.resource))) {
            throw new IllegalArgumentException("Room absent from snapshot. Confirm the room with staff");
        }
        // With a validated calendar, any collision now involves the proposed interval.
        rows.add(request);
        boolean free = !Schedule.firstConflict(rows).isPresent();
        out.println(String.join("\t", revision, query[0], query[1], query[2], Boolean.toString(free)));
        return 0;
    }

    public static void main(String[] args) {
        if (args.length != 1 && args.length != 4) {
            System.err.println("Usage: RoomReview SNAPSHOT.tsv [ROOM START_UTC MINUTES]");
            System.exit(2);
        }
        try {
            String[] query = java.util.Arrays.copyOfRange(args, 1, args.length);
            System.exit(review(Files.readAllLines(Path.of(args[0])), query, System.out, System.err));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Check the input. " + e.getMessage());
            System.exit(2);
        }
    }
}
