import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Usage: java ParallelMonteCarloPi <threads>
 *
 * Answers to the questions:
 *  - More iterations -> more accurate result: the error decreases roughly as 1/sqrt(N).
 *  - With the same number of points and the same seed, a different number of threads changes
 *    the result slightly, because every thread gets its own random sub-sequence (split from
 *    the seed), so a different set of points is generated. The accuracy stays the same.
 *  - Time decreases almost linearly while threads <= CPU cores; after that it stops improving
 *    (and may grow slightly because of the overhead of switching threads).
 */
public class ParallelMonteCarloPi {
    static final long ITERATIONS = 1_000_000_000L;
    static final long SEED = 42;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
            if (threads < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.out.println("Number of threads must be a positive integer");
            return;
        }

        long start = System.nanoTime();
        double pi = computePi(threads, ITERATIONS);
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.printf(Locale.US, "THREADS %d%n", threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", elapsedMs);
    }

    static double computePi(int threads, long iterations) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            SplittableRandom seedRandom = new SplittableRandom(SEED);
            List<Future<Long>> results = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                // distribute the remainder so that the total is exactly `iterations`
                long count = iterations / threads + (i < iterations % threads ? 1 : 0);
                SplittableRandom random = seedRandom.split();
                results.add(pool.submit(() -> countInside(random, count)));
            }

            long inside = 0;
            for (Future<Long> result : results) {
                inside += result.get();
            }
            return 4.0 * inside / iterations;
        } finally {
            pool.shutdown();
        }
    }

    static long countInside(SplittableRandom random, long count) {
        long inside = 0;
        for (long i = 0; i < count; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }
        return inside;
    }
}
