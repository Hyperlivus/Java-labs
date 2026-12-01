import java.util.Optional;
import java.util.Scanner;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Variant 7: among prime numbers not exceeding n, find the one
 * whose binary form contains the maximum number of zeros.
 */
public class Main {

    static final IntPredicate isPrime = n ->
            n >= 2 && IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(d -> n % d == 0);

    static final IntUnaryOperator zeroCount = n ->
            (int) Integer.toBinaryString(n).chars().filter(c -> c == '0').count();

    static Optional<Integer> findMaxZeroPrime(int n) {
        return IntStream.rangeClosed(2, n)
                .filter(isPrime)
                .boxed()
                // reduce keeps the first (smallest) prime on ties
                .reduce((best, p) -> zeroCount.applyAsInt(p) > zeroCount.applyAsInt(best) ? p : best);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Integer n = null;

        System.out.println("Enter n: ");
        while (n == null) {
            try {
                n = Integer.parseInt(scanner.nextLine().trim());
                if (n < 2) {
                    System.out.println("n must be >= 2. Enter again:");
                    n = null;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Enter again:");
            }
        }

        int result = findMaxZeroPrime(n).orElseThrow();
        System.out.println("Prime: " + result);
        System.out.println("Binary: " + Integer.toBinaryString(result)
                + " (" + zeroCount.applyAsInt(result) + " zeros)");
    }
}
