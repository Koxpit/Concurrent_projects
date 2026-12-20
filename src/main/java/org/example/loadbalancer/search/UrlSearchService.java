package org.example.loadbalancer.search;

import org.example.loadbalancer.enums.SearchTypeEnum;

import java.net.URL;
import java.util.List;

public interface UrlSearchService {

    SearchTypeEnum getSearchType();

    URL search(List<URL> urlInstances);
}
