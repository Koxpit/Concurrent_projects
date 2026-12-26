package org.example.workers;

import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;

public class Worker implements Runnable {

    private final int timeoutSeconds;
    private final CountDownLatch countDownLatch;

    public Worker (int timeoutSeconds, CountDownLatch countDownLatch) {
        this.timeoutSeconds = timeoutSeconds;
        this.countDownLatch = countDownLatch;
    }

    @Override
    public void run() {
        try {
            IO.println(
                    Thread.currentThread().getName() + ": начал делать работу в %s".formatted(LocalTime.now())
                    + "\nВремя выполнения работы: %d sec".formatted(timeoutSeconds)
            );
            Thread.sleep(1000L * timeoutSeconds);
            IO.println(Thread.currentThread().getName() + ": завершил работу в %s".formatted(LocalTime.now()));
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        } finally {
            countDownLatch.countDown();
        }
    }
}
