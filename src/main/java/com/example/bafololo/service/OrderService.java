package com.example.bafololo.service;

import com.example.bafololo.dto.request.CustomerRequest;
import com.example.bafololo.dto.request.OrderRequest;
import com.example.bafololo.dto.request.OrderStatusRequest;
import com.example.bafololo.dto.response.BouquetResponse;
import com.example.bafololo.dto.response.CustomerResponse;
import com.example.bafololo.dto.response.OrderResponse;
import com.example.bafololo.entity.Customer;
import com.example.bafololo.entity.FlowerOrder;
import com.example.bafololo.entity.OrderStatus;
import com.example.bafololo.exception.ConflictException;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.repository.CustomerRepository;
import com.example.bafololo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CatalogService catalogService;

    public OrderService(CustomerRepository customerRepository, OrderRepository orderRepository,
                        CatalogService catalogService) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.catalogService = catalogService;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer(customerRepository.nextId(), request.name(), request.phone(), request.email());
        customerRepository.save(customer);
        return new CustomerResponse(customer.id(), customer.name(), customer.phone(), customer.email());
    }

    public OrderResponse createOrder(OrderRequest request) {
        findCustomer(request.customerId());
        BouquetResponse bouquet = catalogService.reserveBouquet(request.bouquetId(), request.quantity());
        BigDecimal totalPrice = bouquet.price().multiply(BigDecimal.valueOf(request.quantity()));

        FlowerOrder order = new FlowerOrder(orderRepository.nextId(), request.customerId(), bouquet.id(),
                request.quantity(), totalPrice, request.deliveryAddress(), request.deliveryDate(), OrderStatus.CREATED);
        return toResponse(orderRepository.save(order));
    }

    public OrderResponse getOrder(Long id) {
        return toResponse(findOrder(id));
    }

    public List<OrderResponse> getCustomerOrders(Long customerId) {
        findCustomer(customerId);
        return orderRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    public synchronized OrderResponse updateStatus(Long id, OrderStatusRequest request) {
        FlowerOrder order = findOrder(id);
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

        FlowerOrder updated = new FlowerOrder(order.id(), order.customerId(), order.bouquetId(), order.quantity(),
                order.totalPrice(), order.deliveryAddress(), order.deliveryDate(), status);
        return toResponse(orderRepository.save(updated));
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
