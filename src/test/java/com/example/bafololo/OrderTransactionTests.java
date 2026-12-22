package com.example.bafololo;

import com.example.bafololo.dto.request.BouquetRequest;
import com.example.bafololo.dto.request.CustomerRequest;
import com.example.bafololo.dto.request.FlowerRequest;
import com.example.bafololo.dto.request.OrderRequest;
import com.example.bafololo.dto.request.OrderStatusRequest;
import com.example.bafololo.entity.OrderStatus;
import com.example.bafololo.event.OrderEventType;
import com.example.bafololo.repository.BouquetRepository;
import com.example.bafololo.repository.CustomerRepository;
import com.example.bafololo.repository.FlowerRepository;
import com.example.bafololo.repository.OrderRepository;
import com.example.bafololo.repository.OutboxEventRepository;
import com.example.bafololo.service.CatalogCacheService;
import com.example.bafololo.service.CatalogService;
import com.example.bafololo.service.OrderCacheService;
import com.example.bafololo.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {"spring.data.redis.database=1", "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false", "app.kafka.outbox.enabled=false"})
class OrderTransactionTests {

    @Autowired
    private CatalogService catalogService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private CatalogCacheService catalogCacheService;
    @Autowired
    private OrderCacheService orderCacheService;
    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private FlowerRepository flowerRepository;
    @Autowired
    private BouquetRepository bouquetRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OutboxEventRepository outboxRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transaction;
    private Long flowerId;
    private Long bouquetId;
    private Long customerId;
    private Long cachedOrderId;

    @BeforeEach
    void setUp() {
        transaction = new TransactionTemplate(transactionManager);
        flowerId = catalogService.createFlower(new FlowerRequest("Rose", "Red", "All year",
                new BigDecimal("100"))).id();
        bouquetId = catalogService.createBouquet(new BouquetRequest("Bouquet", "Roses",
                new BigDecimal("500"), "Gift", List.of(flowerId), 5)).id();
        customerId = orderService.createCustomer(new CustomerRequest("Ivan", "+79990000000",
                "test@example.com")).id();
    }

    @AfterEach
    void cleanUp() {
        transaction.executeWithoutResult(status -> {
            if (customerId != null) {
                var orders = orderRepository.findByCustomerIdOrderByIdAsc(customerId);
                for (var order : orders) {
                    outboxRepository.deleteByOrderId(order.id());
                }
                orderRepository.deleteAll(orders);
                orderRepository.flush();
                customerRepository.deleteById(customerId);
            }
            if (bouquetId != null) {
                bouquetRepository.deleteById(bouquetId);
                bouquetRepository.flush();
            }
            if (flowerId != null) {
                flowerRepository.deleteById(flowerId);
            }
        });
        if (bouquetId != null) {
            redis.delete("bafololo:bouquet:" + bouquetId);
        }
        if (customerId != null) {
            redis.delete("bafololo:customerOrders:" + customerId);
        }
        if (cachedOrderId != null) {
            redis.delete("bafololo:order:" + cachedOrderId);
        }
    }

    @Test
    void failedOrderRollsBackStockAndOrder() {
        long eventsBefore = outboxRepository.count();
        String bouquetKey = "bafololo:bouquet:" + bouquetId;
        String customerOrdersKey = "bafololo:customerOrders:" + customerId;
        assertEquals(5, catalogCacheService.getBouquet(bouquetId).availableQuantity());
        assertTrue(orderCacheService.getCustomerOrders(customerId).isEmpty());
        assertTrue(redis.hasKey(bouquetKey));
        assertTrue(redis.hasKey(customerOrdersKey));

        RuntimeException failure = assertThrows(RuntimeException.class, () ->
                transaction.executeWithoutResult(status -> {
                    orderService.createOrder(orderRequest());
                    assertEquals(3, catalogService.getBouquet(bouquetId).availableQuantity());
                    assertEquals(1, orderService.getCustomerOrders(customerId).size());
                    throw new RuntimeException("Rollback test");
                }));
        assertEquals("Rollback test", failure.getMessage());
        assertTrue(orderService.getCustomerOrders(customerId).isEmpty());
        assertEquals(5, catalogService.getBouquet(bouquetId).availableQuantity());
        assertEquals(eventsBefore, outboxRepository.count());
        assertTrue(redis.hasKey(bouquetKey));
        assertTrue(redis.hasKey(customerOrdersKey));

        orderService.createOrder(orderRequest());
        assertFalse(redis.hasKey(bouquetKey));
        assertFalse(redis.hasKey(customerOrdersKey));
        assertEquals(3, catalogCacheService.getBouquet(bouquetId).availableQuantity());
        assertEquals(1, orderCacheService.getCustomerOrders(customerId).size());
    }

    @Test
    void orderEventsAreStoredOnce() {
        Long orderId = orderService.createOrder(orderRequest()).id();
        orderService.updateStatus(orderId, new OrderStatusRequest(OrderStatus.CONFIRMED));
        orderService.updateStatus(orderId, new OrderStatusRequest(OrderStatus.IN_DELIVERY));
        orderService.updateStatus(orderId, new OrderStatusRequest(OrderStatus.DELIVERED));
        orderService.updateStatus(orderId, new OrderStatusRequest(OrderStatus.DELIVERED));

        var types = outboxRepository.findByOrderIdOrderByIdAsc(orderId).stream()
                .map(event -> event.toEvent().type()).toList();
        assertEquals(List.of(OrderEventType.BouquetOrdered, OrderEventType.OrderDelivered), types);
    }

    @Test
    void failedCancellationRollsBackStatusAndStock() {
        Long orderId = orderService.createOrder(orderRequest()).id();
        cachedOrderId = orderId;
        OrderStatusRequest cancel = new OrderStatusRequest(OrderStatus.CANCELLED);
        String orderKey = "bafololo:order:" + orderId;
        String bouquetKey = "bafololo:bouquet:" + bouquetId;
        String customerOrdersKey = "bafololo:customerOrders:" + customerId;

        assertEquals(OrderStatus.CREATED, orderCacheService.getOrder(orderId).status());
        assertEquals(3, catalogCacheService.getBouquet(bouquetId).availableQuantity());
        assertEquals(1, orderCacheService.getCustomerOrders(customerId).size());
        assertTrue(redis.hasKey(orderKey));
        assertTrue(redis.hasKey(bouquetKey));
        assertTrue(redis.hasKey(customerOrdersKey));

        RuntimeException failure = assertThrows(RuntimeException.class, () ->
                transaction.executeWithoutResult(status -> {
                    orderService.updateStatus(orderId, cancel);
                    assertEquals(5, catalogService.getBouquet(bouquetId).availableQuantity());
                    throw new RuntimeException("Rollback test");
                }));
        assertEquals("Rollback test", failure.getMessage());
        assertEquals(OrderStatus.CREATED, orderService.getOrder(orderId).status());
        assertEquals(3, catalogService.getBouquet(bouquetId).availableQuantity());
        assertTrue(redis.hasKey(orderKey));
        assertTrue(redis.hasKey(bouquetKey));
        assertTrue(redis.hasKey(customerOrdersKey));

        orderService.updateStatus(orderId, cancel);
        assertFalse(redis.hasKey(orderKey));
        assertFalse(redis.hasKey(bouquetKey));
        assertFalse(redis.hasKey(customerOrdersKey));
        assertEquals(OrderStatus.CANCELLED, orderCacheService.getOrder(orderId).status());
        orderService.updateStatus(orderId, cancel);
        assertEquals(OrderStatus.CANCELLED, orderService.getOrder(orderId).status());
        assertEquals(5, catalogService.getBouquet(bouquetId).availableQuantity());
    }

    private OrderRequest orderRequest() {
        return new OrderRequest(customerId, bouquetId, 2, "Flower street, 10", LocalDate.now().plusDays(1));
    }
}
