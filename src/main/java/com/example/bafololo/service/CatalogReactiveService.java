package com.example.bafololo.service;

import com.example.bafololo.dto.response.BouquetStatisticsResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Service
public class CatalogReactiveService {

    private final CatalogEventService catalogEventService;

    public CatalogReactiveService(CatalogEventService catalogEventService) {
        this.catalogEventService = catalogEventService;
    }

    public Flux<BouquetStatisticsResponse> streamStatistics(Long bouquetId) {
        Mono<BouquetStatisticsResponse> statistics = Mono.fromCallable(() -> catalogEventService.getStatistics(bouquetId))
                .subscribeOn(Schedulers.boundedElastic());
        return statistics.repeatWhen(completed -> completed.delayElements(Duration.ofSeconds(2)));
    }
}
