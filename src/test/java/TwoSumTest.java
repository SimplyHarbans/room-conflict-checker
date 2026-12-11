import java.util.Arrays;
import java.util.function.BiFunction;

/** Dependency-free differential test. Run the main method with a JDK. */
public final class TwoSumTest {
    private static int cases;

    private static int[] result(BiFunction<int[], Integer, int[]> method, int[] input, int target) {
        try {
            return method.apply(input, target);
        } catch (IllegalArgumentException absent) {
            return null;
        }
    }

    private static void check(int target, int[] input, int[] expected) {
        int[] original = input.clone();
        int[] one = result(TwoSum::find, input, target);
        int[] two = result(TwoSum::twoPass, input, target);
        if (!Arrays.equals(input, original) || !Arrays.equals(one, expected)
                || !Arrays.equals(two, expected)) {
            throw new AssertionError(Arrays.toString(original) + " target " + target
                    + " expected " + Arrays.toString(expected) + " got "
                    + Arrays.toString(one) + " and " + Arrays.toString(two));
        }
        cases++;
    }

    private static void explore(int[] a, int next) {
        if (next < a.length) {
            for (int n = -2; n <= 2; n++) {
                a[next] = n;
                explore(a, next + 1);
            }
            return;
        }
        for (int target = -5; target <= 5; target++) {
            check(target, a, result(TwoSum::reference, a, target));
        }
    }

    public static void main(String[] args) {
        check(Integer.MIN_VALUE, new int[] {Integer.MAX_VALUE, 1}, null);
        check(Integer.MAX_VALUE, new int[] {Integer.MIN_VALUE, -1}, null);
        check(-1, new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE}, new int[] {0, 1});
        check(7, new int[] {2, 2, 5}, new int[] {0, 2});
        for (int n = 0; n <= 5; n++) explore(new int[n], 0);
        System.out.println("Passed " + cases + " pair checks");
    }
}
