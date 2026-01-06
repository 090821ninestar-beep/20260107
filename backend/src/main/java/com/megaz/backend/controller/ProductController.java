package com.megaz.backend.controller;

import com.megaz.backend.domain.BaseProduct;
import com.megaz.backend.service.ProductService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<BaseProduct>> getAllProducts(@RequestParam(required = false) String region) {
        return ResponseEntity.ok(productService.getAllProducts(region));
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request) {
        productService.createProduct(
            request.getName(), 
            request.getPrice(), 
            request.getStock(), 
            request.getImageUrl(), 
            request.getRegion(),
            request.getDescription()
        );
        return ResponseEntity.ok("Product created successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id, @RequestParam String region) {
        productService.deleteProduct(id, region);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
        productService.updateProduct(
            id,
            request.getName(),
            request.getPrice(),
            request.getStock(),
            request.getImageUrl(),
            request.getRegion(),
            request.getDescription()
        );
        return ResponseEntity.ok("Product updated successfully");
    }
    
    @Data
    public static class ProductRequest {
        private String name;
        private Long price;
        private Integer stock;
        private String imageUrl;
        private String region;
        private String description;
    }
}
