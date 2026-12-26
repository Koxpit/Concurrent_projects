package org.example.loadbalancer.search.register;

import org.example.loadbalancer.enums.SearchTypeEnum;
import org.example.loadbalancer.search.UrlSearchService;
import org.example.loadbalancer.search.impl.RandomUrlSearchService;
import org.example.loadbalancer.search.impl.RoundRobinUrlSearchService;

import java.util.ArrayList;
import java.util.List;

public class UrlSearchServiceRegister {

    private final List<UrlSearchService> urlSearchServices;

    public UrlSearchServiceRegister() {
        urlSearchServices = new ArrayList<>();
        urlSearchServices.add(new RandomUrlSearchService());
        urlSearchServices.add(new RoundRobinUrlSearchService());
    }

    public UrlSearchService getUrlSearchService(SearchTypeEnum searchType) {
        return urlSearchServices.stream()
                .filter(it -> it.getSearchType() == searchType)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Не удалось найти стратегию поиска по searchType=%s".formatted(searchType)
                        )
                );
    }
}
