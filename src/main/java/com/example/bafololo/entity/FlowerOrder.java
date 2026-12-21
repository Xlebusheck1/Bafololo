package com.example.bafololo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "flower_orders")
public class FlowerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "customer_id", insertable = false, updatable = false)
    private Long customerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bouquet_id", nullable = false)
    private Bouquet bouquet;

    @Column(name = "bouquet_id", insertable = false, updatable = false)
    private Long bouquetId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal totalPrice;

    @Column(nullable = false, columnDefinition = "text")
    private String deliveryAddress;

    @Column(nullable = false)
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    protected FlowerOrder() {
    }

    public FlowerOrder(Customer customer, Bouquet bouquet, int quantity, BigDecimal totalPrice,
                       String deliveryAddress, LocalDate deliveryDate) {
        this.customer = customer;
        this.bouquet = bouquet;
        this.customerId = customer.id();
        this.bouquetId = bouquet.id();
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.deliveryAddress = deliveryAddress;
        this.deliveryDate = deliveryDate;
        this.status = OrderStatus.CREATED;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Long id() {
        return id;
    }

    public Long customerId() {
        return customerId;
    }

    public Long bouquetId() {
        return bouquetId;
    }

    public int quantity() {
        return quantity;
    }

    public BigDecimal totalPrice() {
        return totalPrice;
    }

    public String deliveryAddress() {
        return deliveryAddress;
    }

    public LocalDate deliveryDate() {
        return deliveryDate;
    }

    public OrderStatus status() {
        return status;
    }
}
