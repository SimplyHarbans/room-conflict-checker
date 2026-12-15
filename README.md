# Room conflict checker · Java

<a id="check-a-time-window-before-quoting-a-room"></a>

## How much of a room offer can I guarantee?

Birch has a reservation ending at 08:00 UTC. The next musician can start at 08:00. Move that start to 07:45 and the coordinator needs to resolve a 15-minute overlap. This standalone Java checker identifies both bookings, the source lines and the disputed interval before anyone quotes the room.

[Try the Studio booking demo](https://simplyharbans.github.io/workspace/#/demo) · [Explore all demos](https://simplyharbans.github.io/#demos) · [Read the calendar importer](src/main/java/RoomReview.java)

## Review a schedule

Run from the repository root with JDK 11 or later. The tests need only the JDK.

```sh
mkdir -p out
javac -d out src/main/java/*.java src/test/java/*.java
java -cp out RoomReviewTest
java -cp out ScheduleTest
java -cp out TwoSumTest
java -cp out RoomReview examples/after.tsv
java -cp out RoomReview examples/clash.tsv
```

The final command deliberately exits with code 1. Compare these two files for 18 September 2026.

| Input | Result |
| --- | --- |
| [Adjacent bookings](examples/after.tsv) | Exit 0. Three bookings pass at revision 12. |
| [Overlapping bookings](examples/clash.tsv) | Exit 1. Birch bookings A-07 and C-09 on lines 3 and 5 overlap from 07:45 to 08:00 UTC. |

Malformed input returns 2. Both error paths send diagnostics to standard error so the next program receives no data on standard output.

A [snapshot](examples/before.tsv) starts with a tab-separated revision and a booking header. Use a nonnegative revision up to 9,007,199,254,740,991, unique booking IDs, UTC timestamps ending in `:00Z` and durations of 1–1,440 minutes. Each room or booking ID starts with an ASCII letter or digit and may include hyphens and underscores, up to 64 characters.

## Reproduce a delayed reply

First generate two answers for the same hour in Birch. Revision 11 says free and revision 12 says occupied. Both queries succeed. The boolean in the final column tells the desk whether the slot is free.

```sh
java -cp out RoomReview examples/before.tsv Birch 2026-09-18T08:00:00Z 60 > out/before.tsv
java -cp out RoomReview examples/after.tsv Birch 2026-09-18T08:00:00Z 60 > out/after.tsv
```

With Node.js 20+ and [Room Availability Cache](https://github.com/SimplyHarbans/room-availability-cache) checked out beside this repository, replay the replies in reverse order.

```sh
node ../room-availability-cache/desk.js out/before.tsv out/after.tsv
```

The late “free” reply must leave Birch occupied. The checker trusts the supplied revision and calendar coverage. It rejects a query for an absent room. A concurrent booking can still change the answer, so the reservation transaction must recheck availability.

## Does this calendar contain a double booking?

[Schedule.firstConflict](src/main/java/Schedule.java) treats each interval as `[start, end)`. It sorts input indices by start time and remembers the last session in each room. Before the first collision, earlier sessions must all have ended by the start of that last session. This makes one comparison per subsequent booking sufficient.

The scan stops at the first conflict and preserves the original row numbers. Sorting takes O(n log n) time and the check uses O(n) extra space. The [independent test](src/test/java/ScheduleTest.java) counts occupancy one tick at a time across 168,421 ordered schedules with up to four sessions, two rooms and five possible endpoints.

## Two Sum in Java · getting the boundary cases right

The separate [pair search](src/main/java/TwoSum.java) also preserves input order. It returns the earliest second index, then the earliest first index. [TwoSumTest](src/test/java/TwoSumTest.java) compares the implementations across 42,970 cases.

## Why use a wider intermediate?

Adding `2147483647` and `1` as Java integers wraps to `-2147483648`. Computing the complement as a `long` and checking its range prevents this false match.

---

[Compare late events](https://simplyharbans.github.io/ai-engineering/?events=delayed#walkthrough) · [Independent booking checks](https://github.com/SimplyHarbans/timbre-acceptance)

[Portfolio in one minute](https://simplyharbans.github.io/#overview) · [Which test would catch a broken rule?](https://simplyharbans.github.io/blog/one-good-run/)

[Harbans Singh Grewal](https://github.com/SimplyHarbans) · [Software Delivery Intelligence](https://simplyharbans.github.io/ai-engineering/#walkthrough) · [Studio architecture](https://simplyharbans.github.io/timbre/) · [All components](https://simplyharbans.github.io/#projects) · [Engineering blog](https://simplyharbans.github.io/blog/) · [CV](https://simplyharbans.github.io/cv/)
