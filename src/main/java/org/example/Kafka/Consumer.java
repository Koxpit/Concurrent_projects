package org.example.Kafka;

import java.util.concurrent.BlockingQueue;

public class Consumer {

    public void start(BlockingQueue<Integer> queue, long timeout) {
        new Thread(() -> {
            while (true) {
                try {
                    IO.println(Thread.currentThread().getName() + ": " + queue.take());
                    Thread.sleep(timeout);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                    break;
                }
            }
        }).start();
    }
}
