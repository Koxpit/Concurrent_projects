package org.example.arraysum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

public class ArraySumService {

    private final LongAdder arraySumAdder = new LongAdder();

    public static int[] createArray(int elementsCount) {
        var array = new int[elementsCount];
        for (var i = 0; i < elementsCount; i++) {
            array[i] = ThreadLocalRandom.current().nextInt(100);
        }
        return array;
    }

    public static int[] createMaxArray(int elementsCount) {
        var array = new int[elementsCount];
        Arrays.fill(array, Integer.MAX_VALUE);
        return array;
    }

    public void singleThreadSum(int[] array) {
        var start = System.currentTimeMillis();
        var singleThreadSum = singleThreadSumInner(array);
        var singleThreadTime = System.currentTimeMillis() - start;

        IO.println("Single thread sum: " + singleThreadSum);
        IO.println("Single thread time: " + singleThreadTime + " ms");
    }

    public void multiThreadSum(int[] array) {
        var start = System.currentTimeMillis();
        var multiThreadSum = multiThreadSumInner(array);
        var multiThreadTime = System.currentTimeMillis() - start;

        IO.println("Multi thread sum: " + multiThreadSum);
        IO.println("Multi thread time: " + multiThreadTime + " ms");
    }

    private long multiThreadSumInner(int[] array) {
        var processors = Runtime.getRuntime().availableProcessors();
        var chunkSize = Math.max(1, array.length / processors);
        var ranges = splitByChunkSize(array.length, chunkSize);

        try {
            var threads = ranges.stream()
                    .map(range -> new Thread(() -> {
                        var localArraySum = 0L;
                        for (var i = range.from(); i < range.to(); i++) {
                            localArraySum += array[i];
                        }
                        arraySumAdder.add(localArraySum);
                    }))
                    .toList();

            threads.forEach(Thread::start);
            for (var thread : threads) {
                thread.join();
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ex.printStackTrace();
            return 0L;
        }
        return arraySumAdder.sumThenReset();
    }

    private List<Range> splitByChunkSize(int arrayLength, int chunkSize) {
        var chunks = new ArrayList<Range>();

        for (var i = 0; i < arrayLength; i += chunkSize) {
            var end = Math.min(arrayLength, i + chunkSize);
            chunks.add(new Range(i, end));
        }

        return chunks;
    }

    private long singleThreadSumInner(int[] array) {
        var sum = 0L;
        for (var value : array) {
            sum += value;
        }
        return sum;
    }

    private record Range(int from, int to) {}

    // Более дорогой метод
    private List<int[]> splitByChunkSize(int[] array, int chunkSize) {
        var chunks = new ArrayList<int[]>();

        for (var i = 0; i < array.length; i += chunkSize) {
            var end = Math.min(array.length, i + chunkSize);
            chunks.add(Arrays.copyOfRange(array, i, end));
        }

        return chunks;
    }
}
