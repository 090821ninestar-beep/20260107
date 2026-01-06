package com.megaz.backend.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;
    
    // Removed direct @ManyToOne Product
    // Instead store productId and region (to know which table to look up)
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_region", nullable = false)
    private String productRegion; // "Seoul" or "Virginia"

    @Transient
    private BaseProduct product; // Helper field to carry loaded product info for response

    public void setProduct(BaseProduct product) {
        this.product = product;
    }
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Enumerated(EnumType.STRING)
    private OrderStatus status; // ORDERED, CANCELED
    
    private LocalDateTime orderDate;
    
    public void cancel(BaseProduct loadedProduct) {
        this.status = OrderStatus.CANCELED;
        // Logic moved to Service (stock increase)
        // loadedProduct.increaseStock(this.quantity); 
    }
}
