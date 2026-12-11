# Java algorithms · session conflicts and pair search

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

Alternatively, `mvn test` runs both comparisons. The pair search test driver enumerates all arrays of length zero to five over −2 through 2, checks targets −5 through 5 and adds four explicit cases.

## Why use a wider intermediate?

For the array `[2147483647, 1]`, a target of `-2147483648` can appear to match with wrapping arithmetic. The mathematical sum is 2147483648. Computing the complement as a long and checking its bounds prevents that false positive.

[Implementation](src/main/java/TwoSum.java) · [Executable checks](src/test/java/TwoSumTest.java) · [JavaScript](https://github.com/SimplyHarbans/DataStructures_DesignPatterns_JS) · [Python](https://github.com/SimplyHarbans/DataStructures_DesignPatterns_Python3)
