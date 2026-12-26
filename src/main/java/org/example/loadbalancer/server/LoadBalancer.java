package org.example.loadbalancer.server;

import org.example.loadbalancer.enums.SearchTypeEnum;
import org.example.loadbalancer.exceptions.TooManyInstancesException;
import org.example.loadbalancer.search.register.UrlSearchServiceRegister;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class LoadBalancer {

    private static final int INSTANCES_CAPACITY = 10;
    private final List<URL> instances = new ArrayList<>();
    private final UrlSearchServiceRegister urlSearchServiceRegister = new UrlSearchServiceRegister();

    public boolean register(URL url) throws TooManyInstancesException {
        if (instances.size() >= INSTANCES_CAPACITY) {
            throw new TooManyInstancesException();
        }

        boolean registerStatus;
        try {
            instances.add(url);
            registerStatus = true;
        } catch (Exception ex) {
            IO.println("Ошибка регистрации инстанса с хостом=%s".formatted(url.getHost()));
            registerStatus = false;
        }
        return registerStatus;
    }

    public URL get(SearchTypeEnum searchType) {
        return urlSearchServiceRegister.getUrlSearchService(searchType).search(instances);
    }
}
