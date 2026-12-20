package org.example.Kafka;

import java.util.concurrent.LinkedBlockingQueue;

public class KafkaService {

    private static final int QUEUE_CAPACITY = 10;
    private static final int PRODUCERS_COUNT = 4;
    private static final int CONSUMERS_COUNT = 5;
    private static final long BASE_PRODUCER_TIMEOUT_MS = 100;
    private static final long BASE_CONSUMER_TIMEOUT_MS = 200;
    private final Producer producer = new Producer();
    private final Consumer consumer = new Consumer();

    public void process(int requestCount) {
        var queue = new LinkedBlockingQueue<Integer>(QUEUE_CAPACITY);
        int baseRequests = requestCount / PRODUCERS_COUNT;
        int remainder = requestCount % PRODUCERS_COUNT;

        for (int i = 0; i < PRODUCERS_COUNT; i++) {
            int requestsPerProducer = baseRequests + (i < remainder ? 1 : 0);
            producer.start(queue, requestsPerProducer, BASE_PRODUCER_TIMEOUT_MS * i);
        }
        for (int i = 0; i < CONSUMERS_COUNT; i++) {
            consumer.start(queue, BASE_CONSUMER_TIMEOUT_MS * i);
        }
    }
}
