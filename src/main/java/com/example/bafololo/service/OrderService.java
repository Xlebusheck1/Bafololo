package com.example.bafololo.service;

import com.example.bafololo.dto.request.CustomerRequest;
import com.example.bafololo.dto.request.OrderRequest;
import com.example.bafololo.dto.request.OrderStatusRequest;
import com.example.bafololo.dto.response.CustomerResponse;
import com.example.bafololo.dto.response.OrderResponse;
import com.example.bafololo.entity.Bouquet;
import com.example.bafololo.entity.Customer;
import com.example.bafololo.entity.FlowerOrder;
import com.example.bafololo.entity.OrderStatus;
import com.example.bafololo.entity.OutboxEvent;
import com.example.bafololo.event.OrderEventType;
import com.example.bafololo.exception.ConflictException;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.repository.CustomerRepository;
import com.example.bafololo.repository.OrderRepository;
import com.example.bafololo.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CatalogService catalogService;
    private final CacheInvalidator cacheInvalidator;
    private final OutboxEventRepository outboxRepository;

    public OrderService(CustomerRepository customerRepository, OrderRepository orderRepository,
                        CatalogService catalogService, CacheInvalidator cacheInvalidator,
                        OutboxEventRepository outboxRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.catalogService = catalogService;
        this.cacheInvalidator = cacheInvalidator;
        this.outboxRepository = outboxRepository;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = customerRepository.save(new Customer(request.name(), request.phone(), request.email()));
        return new CustomerResponse(customer.id(), customer.name(), customer.phone(), customer.email());
    }

    public OrderResponse createOrder(OrderRequest request) {
        Customer customer = findCustomer(request.customerId());
        Bouquet bouquet = catalogService.reserveBouquet(request.bouquetId(), request.quantity());
        BigDecimal totalPrice = bouquet.price().multiply(BigDecimal.valueOf(request.quantity()));

        FlowerOrder order = new FlowerOrder(customer, bouquet, request.quantity(), totalPrice,
                request.deliveryAddress(), request.deliveryDate());
        orderRepository.save(order);
        outboxRepository.save(new OutboxEvent(OrderEventType.BouquetOrdered, order));
        cacheInvalidator.evictAfterCommit("customerOrders", customer.id());
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return toResponse(findOrder(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(Long customerId) {
        findCustomer(customerId);
        return orderRepository.findByCustomerIdOrderByIdAsc(customerId).stream().map(this::toResponse).toList();
    }

    public OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        FlowerOrder order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
        OrderStatus status = request.status();

        if (order.status() == status) {
            return toResponse(order);
        }
        if (!canChangeStatus(order.status(), status)) {
            throw new ConflictException("Invalid order status transition");
        }
        if (status == OrderStatus.CANCELLED) {
            catalogService.returnBouquet(order.bouquetId(), order.quantity());
        }

        order.setStatus(status);
        if (status == OrderStatus.DELIVERED) {
            outboxRepository.save(new OutboxEvent(OrderEventType.OrderDelivered, order));
        }
        cacheInvalidator.evictAfterCommit("order", order.id());
        cacheInvalidator.evictAfterCommit("customerOrders", order.customerId());
        return toResponse(order);
    }

    private boolean canChangeStatus(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case CREATED -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.IN_DELIVERY || next == OrderStatus.CANCELLED;
            case IN_DELIVERY -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }

    private FlowerOrder findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
    }

    private OrderResponse toResponse(FlowerOrder order) {
        return new OrderResponse(order.id(), order.customerId(), order.bouquetId(), order.quantity(),
                order.totalPrice(), order.deliveryAddress(), order.deliveryDate(), order.status());
    }
}
