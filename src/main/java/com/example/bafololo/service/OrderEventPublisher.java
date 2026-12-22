package com.example.bafololo.service;

import com.example.bafololo.entity.OutboxEvent;
import com.example.bafololo.event.OrderEvent;
import com.example.bafololo.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.kafka.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);
    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper;
    private final String topic;

    public OrderEventPublisher(OutboxEventRepository repository, KafkaTemplate<String, String> kafkaTemplate,
                               ObjectMapper mapper, @Value("${app.kafka.topic}") String topic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.mapper = mapper;
        this.topic = topic;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishNext() {
        OutboxEvent outbox = repository.findNextForUpdate().orElse(null);
        if (outbox == null) {
            return;
        }

        OrderEvent event = outbox.toEvent();
        try {
            kafkaTemplate.send(topic, event.orderId().toString(), mapper.writeValueAsString(event))
                    .get(15, TimeUnit.SECONDS);
            outbox.markPublished();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            log.warn("Order event {} will be retried: {}", event.eventId(), exception.getMessage());
        }
    }
}
