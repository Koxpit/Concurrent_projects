package org.example.workers;

import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class WorkerService {

    private final Random random = new Random();

    public void process(int workersCount) {
        try {
            var latch = new CountDownLatch(workersCount);
            for (int i = 0; i < workersCount; i++) {
                new Thread(new Worker(random.nextInt(1, 5), latch)).start();
            }
            latch.await();
            IO.println("Все работы завершены");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ex.printStackTrace();
        }
    }
}
