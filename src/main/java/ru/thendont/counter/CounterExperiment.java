package ru.thendont.counter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class CounterExperiment {

    public static void run(String name, Runnable incrementTask, int threads, int incrementsPerThread) {
        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            long start = System.nanoTime();

            for (int i = 0; i < threads; i++)
                pool.submit(() -> {
                    for (int j = 0; j < incrementsPerThread; j++)
                        incrementTask.run();
                });

            pool.shutdown();
            try {
                if (!pool.awaitTermination(1, TimeUnit.MINUTES))
                    pool.shutdownNow();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                pool.shutdownNow();
            }

            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%-20s threads=%d expected=%d elapsed=%d ms%n", name, threads, threads * incrementsPerThread, elapsedMs);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }
}