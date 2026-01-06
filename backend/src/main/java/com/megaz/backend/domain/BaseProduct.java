package com.megaz.backend.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class BaseProduct implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // "Seoul" or "Virginia"
    private String region;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private Long price;
    
    @Column(nullable = false)
    private Integer stock;
    
    private String imageUrl;

    @Column(length = 1000)
    private String description;
    
    public void decreaseStock(int quantity) {
        if (this.stock < quantity) {
            throw new RuntimeException("Out of stock");
        }
        this.stock -= quantity;
    }
    
    public void increaseStock(int quantity) {
        this.stock += quantity;
    }

    public void update(String name, Long price, Integer stock, String imageUrl, String region) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.region = region;
    }
}
