# Two Sum in Java · getting the boundary cases right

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
javac --release 11 -d out src/main/java/TwoSum.java src/test/java/TwoSumTest.java
java -cp out TwoSum
java -cp out TwoSumTest
```

Alternatively, `mvn test` runs the same comparison. The test driver enumerates all arrays of length zero to five over −2 through 2, checks targets −5 through 5 and adds four explicit cases.

## Why use a wider intermediate?

For the array `[2147483647, 1]`, a target of `-2147483648` can appear to match with wrapping arithmetic. The mathematical sum is 2147483648. Computing the complement as a long and checking its bounds prevents that false positive.

[Implementation](src/main/java/TwoSum.java) · [Executable checks](src/test/java/TwoSumTest.java) · [JavaScript](https://github.com/SimplyHarbans/DataStructures_DesignPatterns_JS) · [Python](https://github.com/SimplyHarbans/DataStructures_DesignPatterns_Python3)
