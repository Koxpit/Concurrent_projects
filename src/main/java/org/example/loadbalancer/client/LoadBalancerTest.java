package org.example.loadbalancer.client;

import org.example.loadbalancer.enums.SearchTypeEnum;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

public class LoadBalancerTest {

    private final LoadBalancerClient loadBalancerClient;

    public LoadBalancerTest(int instancesCount, SearchTypeEnum searchType) {
        loadBalancerClient = new LoadBalancerClient(instancesCount, searchType);
    }

    public void sendRequestsToLoadBalancer(int requestsCount) {
        var start = LocalTime.now();
        IO.println("Старт отправки запросов: " + start);
        var futureTasks = new ArrayList<CompletableFuture<Void>>();
        for (int i = 1; i <= requestsCount; i++) {
            futureTasks.add(loadBalancerClient.sendRequestAsync("Hello world-%d".formatted(i)));
        }
        CompletableFuture.allOf(futureTasks.toArray(new CompletableFuture[0])).join();
        loadBalancerClient.shutdown();
        var finish = LocalTime.now();
        IO.println("Запросы отправились: " + finish);
        IO.println("Время выполнения: " + Duration.between(start, finish).toMillis() + " мс");
    }
}
