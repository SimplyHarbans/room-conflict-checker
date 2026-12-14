# Room Conflict Checker

**Harbans Singh Grewal** · Technical Lead & Solutions Architect · [End-to-end Software Delivery Intelligence](https://simplyharbans.github.io/ai-engineering/#lifecycle) · [CV](https://simplyharbans.github.io/cv/)

**Scheduling · Java**

Before quoting a room, I check the whole interval against one schedule revision. The Java example reports exactly where commitments overlap so the coordinator can resolve the conflict.

[Run Studio](https://simplyharbans.github.io/workspace/#/demo) · [Spring AI traces and private launch](https://simplyharbans.github.io/studio-ai/) · [Architecture](https://simplyharbans.github.io/timbre/) · [All components](https://simplyharbans.github.io/#projects) · [Port Call](https://simplyharbans.github.io/port-call/) · [Engineering blog](https://simplyharbans.github.io/blog/)

## Check a time window before quoting a room

Give the [clashing schedule](examples/clash.tsv) to the CLI. It must identify the two reservations and their 15-minute overlap. A clean snapshot only speaks for its own revision.

Send the before and after replies to the [availability cache](https://github.com/SimplyHarbans/room-availability-cache). The later network response can contain the older calendar.

---

Birch is free at 08:00 UTC. A second group wants to start at 07:45. Which confirmed reservation would they interrupt, and for how long?

This Java tool checks a snapshot before a coordinator offers a time. It uses the rooms from [Timbre](https://github.com/SimplyHarbans/timbre-studio) with explicit fictional dates and durations. It never changes a reservation.

## Review a schedule

Use JDK 11 or later. Run from the repository root.

```sh
javac --release 11 -d out src/main/java/Schedule.java src/main/java/RoomReview.java src/test/java/RoomReviewTest.java
java -cp out RoomReviewTest
java -cp out RoomReview examples/after.tsv
java -cp out RoomReview examples/clash.tsv
```

The last command exits with code 1. Birch bookings A-07 and C-09 on lines 3 and 5 overlap for 15 minutes, from 07:45 to 08:00 UTC on 18 September 2026. The earlier [after snapshot](examples/after.tsv) has adjacent bookings and passes. Review the first conflict, correct the source and check again. Malformed input returns 2. Both failure modes leave standard output empty for downstream consumers.

A [snapshot](examples/before.tsv) begins with `revision` and a nonnegative integer up to 9,007,199,254,740,991, separated by a tab. The next line names the four tab-separated fields. Each booking ID must be unique. Room and booking IDs are case-sensitive ASCII letters and digits, with hyphens or underscores permitted after the first character, up to 64 characters. Use UTC at whole minutes with seconds set to 00 and a duration of 1 to 1,440 minutes.

## Reproduce a delayed reply

Generate two answers to the same question. With [Room Availability Cache](https://github.com/SimplyHarbans/room-availability-cache) checked out beside this repository, Node.js 20+ can replay them in reverse order.

```sh
java -cp out RoomReview examples/before.tsv Birch 2026-09-18T08:00:00Z 60 > out/before.tsv
java -cp out RoomReview examples/after.tsv Birch 2026-09-18T08:00:00Z 60 > out/after.tsv
node ../room-availability-cache/desk.js out/before.tsv out/after.tsv
```

Each successful query prints one TSV row with revision, room, UTC start, minutes and a boolean. Revision 11 says free. Revision 12 says occupied. An occupied slot is a valid answer and returns 0. The tool declines queries for rooms absent from the snapshot. It assumes the supplied calendar covers the requested period and trusts the supplied revision. A real booking still needs an atomic check against the latest calendar.

## Does this calendar contain a double booking?

A workshop ends at 11 and the next one starts at 11. Both can use the same room. The [schedule checker](src/main/java/Schedule.java) treats time as a half-open interval `[start, end)` on one common clock. Convert local dates to that clock before checking. Each resource ID represents one exclusive calendar.

```java
var sessions = java.util.List.of(
    new Schedule.Session("Loft", 660, 720),
    new Schedule.Session("Loft", 600, 660),
    new Schedule.Session("Hall", 600, 720),
    new Schedule.Session("Loft", 690, 750));
Schedule.firstConflict(sessions).ifPresent(pair ->
    System.out.println(pair.first + " and " + pair.second)); // input rows 0 and 3
```

Sorting a copy by start time keeps the original row numbers available for a useful error report. Until the first collision, each resource's previous session ends before or at the next start. Remembering just that last row per resource is sufficient. Equal starts preserve input order. The check takes O(n log n) time and O(n) space and returns the first conflict it encounters. A write still needs to check the current schedule atomically.

The [independent test](src/test/java/ScheduleTest.java) counts occupancy one tick at a time. It compares all 168,421 ordered schedules of up to four sessions across two rooms and five possible endpoints, including duplicates. Separate tests cover invalid intervals and extreme times.

## Two Sum in Java · getting the boundary cases right

Does a faster algorithm return the *same pair* as the simple version? This small Java project compares three strategies, including the case where subtracting two valid integers produces a value outside the integer range.

```java
TwoSum.find(new int[] {2, 2, 5}, 7);  // [0, 2]
```

Choose the earliest second index, then the earliest first index. Each position can be used once. The input stays unchanged. With no match the Java API throws `IllegalArgumentException`.

| Method | Expected time | Extra space | What it demonstrates |
| --- | --- | --- | --- |
| `reference` | O(n²) | O(1) | A short, independent specification |
| `twoPass` | O(n) | O(n) | Keep the first occurrence of each value and require i < j |
| `find` | O(n) | O(n) | Check the complement before inserting each item |

## Run with JDK 11 or later

```sh
javac --release 11 -d out src/main/java/TwoSum.java src/test/java/TwoSumTest.java src/main/java/Schedule.java src/test/java/ScheduleTest.java
java -cp out ScheduleTest
java -cp out TwoSum
java -cp out TwoSumTest
```

Alternatively, `mvn test` runs the schedule, snapshot and pair checks. The pair search test driver enumerates all arrays of length zero to five over −2 through 2, checks targets −5 through 5 and adds four explicit cases.

## Why use a wider intermediate?

For the array `[2147483647, 1]`, a target of `-2147483648` can appear to match with wrapping arithmetic. The mathematical sum is 2147483648. Computing the complement as a long and checking its bounds prevents that false positive.

[Implementation](src/main/java/TwoSum.java) · [Executable checks](src/test/java/TwoSumTest.java) · [JavaScript](https://github.com/SimplyHarbans/room-availability-cache) · [Python](https://github.com/SimplyHarbans/timbre-acceptance)
