package com.example.bafololo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bouquets")
public class Bouquet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String name;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal price;

    @Column(nullable = false, columnDefinition = "text")
    private String category;

    @ManyToMany
    @JoinTable(name = "bouquet_flowers",
            joinColumns = @JoinColumn(name = "bouquet_id"),
            inverseJoinColumns = @JoinColumn(name = "flower_id"))
    @OrderColumn(name = "position")
    private List<Flower> flowers = new ArrayList<>();

    @Column(nullable = false)
    private int availableQuantity;

    protected Bouquet() {
    }

    public Bouquet(String name, String description, BigDecimal price, String category,
                   List<Flower> flowers, int availableQuantity) {
        update(name, description, price, category, flowers, availableQuantity);
    }

    public void update(String name, String description, BigDecimal price, String category,
                       List<Flower> flowers, int availableQuantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.flowers.clear();
        this.flowers.addAll(flowers);
        this.availableQuantity = availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public BigDecimal price() {
        return price;
    }

    public String category() {
        return category;
    }

    public List<Flower> flowers() {
        return flowers;
    }

    public int availableQuantity() {
        return availableQuantity;
    }
}
