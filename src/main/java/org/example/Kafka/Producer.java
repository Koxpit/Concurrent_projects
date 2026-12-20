package org.example.Kafka;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Producer {

    public void start(BlockingQueue<Integer> queue, int requestCount, long timeout) {
        new Thread(() -> {
            try {
                for (int i = 0; i < requestCount; i++) {
                    queue.put(ThreadLocalRandom.current().nextInt(100));
                    Thread.sleep(timeout);
                }
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }).start();
    }
}
