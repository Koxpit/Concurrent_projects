package org.example.counter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class CounterTask {

    private static final int THREADS_COUNT = 10;
    private final AtomicInteger atomicCounter = new AtomicInteger(0);
    private int counter = 0;
    private final ExecutorService executor = Executors.newFixedThreadPool(THREADS_COUNT);

    public void startCountAtomic(int iterationCount) {
        IO.println("Старт Atomic инкремента");
        processIncrement(this::incrementAtomic, iterationCount);
        IO.println("Итоговое число (Atomic): " + atomicCounter.get());
    }

    public void startCountSynchronized(int iterationCount) {
        IO.println("Старт Synchronized инкремента");
        processIncrement(this::increment, iterationCount);
        IO.println("Итоговое число (Synchronized): " + counter);
    }

    private void processIncrement(Runnable incrementProcess, int iterationCount) {
        var start = System.nanoTime();
        try {
            var countDownLatch = new CountDownLatch(THREADS_COUNT);
            for (int i = 0; i < THREADS_COUNT; i++) {
                executor.execute(() -> {
                            try {
                                for (int c = 0; c < iterationCount / THREADS_COUNT; c++) {
                                    incrementProcess.run();
                                }
                            } finally {
                                countDownLatch.countDown();
                            }
                        }
                );
            }

            countDownLatch.await();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
        var end = System.nanoTime();
        IO.println("Время выполнения: " + (end - start) / 1_000_000 + " мс");
    }

    private void incrementAtomic() {
        atomicCounter.incrementAndGet();
    }

    private synchronized void increment() {
        ++counter;
    }
}
