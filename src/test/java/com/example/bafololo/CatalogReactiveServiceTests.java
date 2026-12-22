package com.example.bafololo;

import com.example.bafololo.dto.response.BouquetStatisticsResponse;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.service.CatalogEventService;
import com.example.bafololo.service.CatalogReactiveService;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CatalogReactiveServiceTests {

    private final CatalogEventService catalogEventService = mock(CatalogEventService.class);
    private final CatalogReactiveService reactiveService = new CatalogReactiveService(catalogEventService);

    @Test
    void streamsUpdatedStatistics() {
        var first = new BouquetStatisticsResponse(1L, 0, 0);
        var updated = new BouquetStatisticsResponse(1L, 2, 1);
        when(catalogEventService.getStatistics(1L)).thenReturn(first, updated);

        StepVerifier.create(reactiveService.streamStatistics(1L).take(2))
                .expectNext(first, updated)
                .expectComplete()
                .verify(Duration.ofSeconds(8));
    }

    @Test
    void reportsMissingBouquet() {
        when(catalogEventService.getStatistics(99L)).thenThrow(new NotFoundException("Bouquet not found"));

        StepVerifier.create(reactiveService.streamStatistics(99L))
                .expectError(NotFoundException.class)
                .verify(Duration.ofSeconds(5));
    }
}
