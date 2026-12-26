package org.example.loadbalancer.client;

import org.example.loadbalancer.exceptions.TooManyInstancesException;
import org.example.loadbalancer.server.LoadBalancer;
import org.example.loadbalancer.enums.SearchTypeEnum;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoadBalancerClient {

    private final ExecutorService executor = Executors.newFixedThreadPool(200);
    private final LoadBalancer loadBalancer = new LoadBalancer();
    private final SearchTypeEnum searchType;

    public LoadBalancerClient(int instancesCount, SearchTypeEnum searchType) {
        try {
            for (int i = 0; i < instancesCount; i++) {
                var url = new URI("https://example-%d.com".formatted(i)).toURL();
                var result = loadBalancer.register(url);
                IO.println("Did URL with uri=%s registered? %s".formatted(url.toURI().toString(), result));
            }
        } catch (URISyntaxException | MalformedURLException | TooManyInstancesException ex) {
            ex.printStackTrace();
        }
        this.searchType = searchType;
    }

    public void sendRequest(String request) {
        try {
            Thread.sleep(200);
            var url = loadBalancer.get(searchType);
            IO.println("Send request with content: %s\nTo server: %s".formatted(request, url.toURI()));
        } catch (InterruptedException | URISyntaxException ex) {
            ex.printStackTrace();
        }
    }

    public CompletableFuture<Void> sendRequestAsync(String request) {
        return CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(200);
                var url = loadBalancer.get(searchType);
                IO.println("Send request with content: %s\nTo server: %s".formatted(request, url.toURI()));
            } catch (InterruptedException | URISyntaxException ex) {
                ex.printStackTrace();
            }
        }, executor);
    }

    public void shutdown() {
        executor.shutdown();
    }
}
