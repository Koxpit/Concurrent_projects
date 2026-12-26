package org.example.counter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;

public class CounterService {

    private static final int THREADS_COUNT = 11;

    public void startCountAtomic(int iterationCount) {
        var atomicCounter = new AtomicInteger(0);
        runCounter("Atomic", atomicCounter::incrementAndGet, atomicCounter::get, iterationCount);
    }

    public void startCount(int iterationCount) {
        var counter = new Counter(0);
        runCounter("unsafe", counter::increment, counter::getCounter, iterationCount);
    }

    public void startCountSynchronized(int iterationCount) {
        var synchronizedCounter = new SynchronizedCounter(0);
        runCounter("Synchronized", synchronizedCounter::incrementSynchronized, synchronizedCounter::getCounter, iterationCount);
    }

    private void runCounter(String label, Runnable incrementAction, IntSupplier resultSupplier, int iterationCount) {
        IO.println("Старт " + label + " инкремента");
        try {
            processIncrement(incrementAction, iterationCount);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ex.printStackTrace();
            return;
        }
        IO.println("Итоговое число (" + label + "): " + resultSupplier.getAsInt());
    }

    private void processIncrement(Runnable incrementProcess, int iterationCount) throws InterruptedException {
        var executor = Executors.newFixedThreadPool(THREADS_COUNT);
        var countDownLatch = new CountDownLatch(THREADS_COUNT);
        var iterationCountPerThread = iterationCount / THREADS_COUNT;
        var remainder = iterationCount % THREADS_COUNT;
        var start = System.nanoTime();
        try {
            for (int i = 0; i < THREADS_COUNT; i++) {
                var currentThreadIterations = iterationCountPerThread + (i < remainder ? 1 : 0);
                executor.execute(() -> {
                            try {
                                for (int c = 0; c < currentThreadIterations; c++) {
                                    incrementProcess.run();
                                }
                            } finally {
                                countDownLatch.countDown();
                            }
                        }
                );
            }

            countDownLatch.await();
            var end = System.nanoTime();
            IO.println("Время выполнения: " + (end - start) / 1_000_000 + " мс");
        } finally {
            executor.shutdown();
        }
    }

    private class Counter {
        private int counter;

        public Counter(int counter) {
            this.counter = counter;
        }

        private void increment() {
            ++counter;
        }

        public int getCounter() {
            return this.counter;
        }
    }

    private class SynchronizedCounter {
        private volatile int counter;

        public SynchronizedCounter(int counter) {
            this.counter = counter;
        }

        private synchronized void incrementSynchronized() {
            ++counter;
        }

        public int getCounter() {
            return this.counter;
        }
    }
}
