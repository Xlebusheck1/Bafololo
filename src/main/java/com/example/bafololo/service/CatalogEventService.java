package com.example.bafololo.service;

import com.example.bafololo.dto.response.BouquetStatisticsResponse;
import com.example.bafololo.event.OrderEvent;
import com.example.bafololo.event.OrderEventType;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.repository.BouquetRepository;
import com.example.bafololo.repository.ProcessedOrderEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class CatalogEventService {

    private final ObjectMapper mapper;
    private final ProcessedOrderEventRepository eventRepository;
    private final BouquetRepository bouquetRepository;

    public CatalogEventService(ObjectMapper mapper, ProcessedOrderEventRepository eventRepository,
                               BouquetRepository bouquetRepository) {
        this.mapper = mapper;
        this.eventRepository = eventRepository;
        this.bouquetRepository = bouquetRepository;
    }

    @KafkaListener(topics = "${app.kafka.topic}")
    @Transactional
    public void receive(String message) {
        OrderEvent event;
        try {
            event = mapper.readValue(message, OrderEvent.class);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid Kafka event", exception);
        }
        eventRepository.recordEvent(event.eventId(), event.type().name(), event.orderId(),
                event.bouquetId(), event.quantity(), event.occurredAt());
    }

    @Transactional(readOnly = true)
    public BouquetStatisticsResponse getStatistics(Long bouquetId) {
        if (!bouquetRepository.existsById(bouquetId)) {
            throw new NotFoundException("Bouquet not found: " + bouquetId);
        }
        return new BouquetStatisticsResponse(bouquetId,
                eventRepository.totalQuantity(bouquetId, OrderEventType.BouquetOrdered),
                eventRepository.totalQuantity(bouquetId, OrderEventType.OrderDelivered));
    }
}
