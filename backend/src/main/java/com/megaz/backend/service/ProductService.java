package com.megaz.backend.service;

import com.megaz.backend.domain.Product;
import com.megaz.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    


    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "'all_products'")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "products", key = "'all_products'")
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "products", key = "'all_products'")
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "products", key = "'all_products'")
    public Product updateProduct(Long id, Product updatedDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.update(
                updatedDetails.getName(),
                updatedDetails.getPrice(),
                updatedDetails.getStock(),
                updatedDetails.getImageUrl()
        );
        
        return product;
    }
}
