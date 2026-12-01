import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
