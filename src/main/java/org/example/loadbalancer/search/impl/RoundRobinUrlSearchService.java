package org.example.loadbalancer.search.impl;

import org.example.loadbalancer.enums.SearchTypeEnum;
import org.example.loadbalancer.search.UrlSearchService;

import java.net.URL;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinUrlSearchService implements UrlSearchService {

    private final AtomicInteger counter = new AtomicInteger(-1);

    @Override
    public SearchTypeEnum getSearchType() {
        return SearchTypeEnum.ROUND_ROBIN;
    }

    @Override
    public URL search(List<URL> urlInstances) {
        var index = counter.incrementAndGet();
        var instancesCount = urlInstances.size();
        if (index == urlInstances.size()) {
            counter.set(0);
        }
        return urlInstances.get(index % instancesCount);
    }
}
