import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Earliest completing pair, breaking ties by the earliest first index. */
public final class TwoSum {
    private TwoSum() {}

    public static int[] find(int[] values, int target) {
        Objects.requireNonNull(values, "values");
        Map<Integer, Integer> first = new HashMap<>();
        for (int j = 0; j < values.length; j++) {
            // The subtraction can exceed the range of an int.
            long needed = (long) target - values[j];
            if (needed >= Integer.MIN_VALUE && needed <= Integer.MAX_VALUE) {
                Integer i = first.get((int) needed);
                if (i != null) return new int[] {i, j};
            }
            first.putIfAbsent(values[j], j);
        }
        throw new IllegalArgumentException("No two sum solution");
    }

    /** A two-pass alternative. First occurrence indexes also handle duplicates. */
    public static int[] twoPass(int[] values, int target) {
        Map<Long, Integer> first = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            first.putIfAbsent((long) values[i], i);
        }
        for (int j = 1; j < values.length; j++) {
            Integer i = first.get((long) target - values[j]);
            if (i != null && i < j) return new int[] {i, j};
        }
        throw new IllegalArgumentException("No two sum solution");
    }

    public static int[] reference(int[] values, int target) {
        for (int j = 1; j < values.length; j++) {
            for (int i = 0; i < j; i++) {
                if ((long) values[i] + values[j] == target) return new int[] {i, j};
            }
        }
        throw new IllegalArgumentException("No two sum solution");
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(find(new int[] {2, 7, 11, 15}, 9)));
    }
}
