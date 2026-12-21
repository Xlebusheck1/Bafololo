package com.example.bafololo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "flowers")
public class Flower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String name;

    @Column(nullable = false, columnDefinition = "text")
    private String color;

    @Column(nullable = false, columnDefinition = "text")
    private String season;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal price;

    protected Flower() {
    }

    public Flower(String name, String color, String season, BigDecimal price) {
        this.name = name;
        this.color = color;
        this.season = season;
        this.price = price;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String color() {
        return color;
    }

    public String season() {
        return season;
    }

    public BigDecimal price() {
        return price;
    }
}
