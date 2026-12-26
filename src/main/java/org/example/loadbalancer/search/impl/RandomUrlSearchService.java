package org.example.loadbalancer.search.impl;

import org.example.loadbalancer.enums.SearchTypeEnum;
import org.example.loadbalancer.search.UrlSearchService;

import java.net.URL;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomUrlSearchService implements UrlSearchService {

    @Override
    public SearchTypeEnum getSearchType() {
        return SearchTypeEnum.RANDOM;
    }

    @Override
    public URL search(List<URL> urlInstances) {
        return urlInstances.get(ThreadLocalRandom.current().nextInt(0, urlInstances.size() - 1));
    }
}
