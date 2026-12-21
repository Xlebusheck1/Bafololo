package com.example.bafololo;

import com.example.bafololo.dto.request.BouquetRequest;
import com.example.bafololo.dto.request.CustomerRequest;
import com.example.bafololo.dto.request.FlowerRequest;
import com.example.bafololo.dto.request.OrderRequest;
import com.example.bafololo.dto.request.OrderStatusRequest;
import com.example.bafololo.entity.OrderStatus;
import com.example.bafololo.repository.BouquetRepository;
import com.example.bafololo.repository.CustomerRepository;
import com.example.bafololo.repository.FlowerRepository;
import com.example.bafololo.repository.OrderRepository;
import com.example.bafololo.service.CatalogService;
import com.example.bafololo.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.data.redis.database=1")
class OrderTransactionTests {

    @Autowired
    private CatalogService catalogService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private FlowerRepository flowerRepository;
    @Autowired
    private BouquetRepository bouquetRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transaction;
    private Long flowerId;
    private Long bouquetId;
    private Long customerId;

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
                orderRepository.deleteAll(orderRepository.findByCustomerIdOrderByIdAsc(customerId));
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
    }

    @Test
    void failedOrderRollsBackStockAndOrder() {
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
    }

    @Test
    void failedCancellationRollsBackStatusAndStock() {
        Long orderId = orderService.createOrder(orderRequest()).id();
        OrderStatusRequest cancel = new OrderStatusRequest(OrderStatus.CANCELLED);

        RuntimeException failure = assertThrows(RuntimeException.class, () ->
                transaction.executeWithoutResult(status -> {
                    orderService.updateStatus(orderId, cancel);
                    assertEquals(5, catalogService.getBouquet(bouquetId).availableQuantity());
                    throw new RuntimeException("Rollback test");
                }));
        assertEquals("Rollback test", failure.getMessage());
        assertEquals(OrderStatus.CREATED, orderService.getOrder(orderId).status());
        assertEquals(3, catalogService.getBouquet(bouquetId).availableQuantity());

        orderService.updateStatus(orderId, cancel);
        orderService.updateStatus(orderId, cancel);
        assertEquals(OrderStatus.CANCELLED, orderService.getOrder(orderId).status());
        assertEquals(5, catalogService.getBouquet(bouquetId).availableQuantity());
    }

    private OrderRequest orderRequest() {
        return new OrderRequest(customerId, bouquetId, 2, "Flower street, 10", LocalDate.now().plusDays(1));
    }
}
