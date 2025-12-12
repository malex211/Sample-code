package com.arpanix.service;

import com.arpanix.error.UnknownSearchServiceException;
import com.arpanix.model.search.SearchQuery;
import com.arpanix.model.search.SearchResultList;
import com.arpanix.persistence.model.SearchConfigEntity;
import com.arpanix.persistence.model.SearchEngineType;
import com.arpanix.service.search.SearchService;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SearchDispatcherService {
  private final Map<SearchEngineType, SearchService> searchServices;

  public SearchDispatcherService(final Collection<SearchService> searchServices) {
    this.searchServices = new EnumMap<>(SearchEngineType.class);
    for (final SearchService searchService : searchServices) {
      log.info(
          "Registering search service={} for engine={}",
          searchService.getClass().getSimpleName(),
          searchService.getSupportedEngine());
      this.searchServices.put(searchService.getSupportedEngine(), searchService);
    }
  }

  public SearchResultList dispatchSearch(final SearchConfigEntity searchConfig) {
    final SearchService searchService = searchServices.get(searchConfig.getSupportedEngine());
    if (searchService == null) {
      log.warn("No search service found for engine={}", searchConfig.getSupportedEngine());
      throw new UnknownSearchServiceException(
          "Could not find search service for configuration=%s and engine=%s"
              .formatted(searchConfig.getName(), searchConfig.getSupportedEngine()));
    }

    log.info(
        "Dispatching search={} to service={}",
        searchConfig.getName(),
        searchService.getClass().getSimpleName());
    return searchService.search(mapToSearchQuery(searchConfig));
  }

  private SearchQuery mapToSearchQuery(final SearchConfigEntity searchConfigEntity) {
    return new SearchQuery(searchConfigEntity.getName(), searchConfigEntity.getUrl());
  }
}
