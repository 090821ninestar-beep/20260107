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
    // Cache key needs to include region. Note: region can be null.
    // Ideally we should have separate cache entries.
    // Since region is optional, if null -> all products? Or check logic.
    // User request: "어드민 페이지에서 상품 목록 관리 카테고리에서 서울 상품 목록과 버지니아 상품 목록을 도메인을 통해 조회할 수 있도록"
    // So if region is provided, filter.
    @Cacheable(value = "products", key = "#region != null ? #region : 'all'")
    public List<Product> getAllProducts(String region) {
        if (region != null && !region.isEmpty()) {
            return productRepository.findAllByRegion(region);
        }
        return productRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product updateProduct(Long id, Product updatedDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.update(
                updatedDetails.getName(),
                updatedDetails.getPrice(),
                updatedDetails.getStock(),
                updatedDetails.getImageUrl(),
                updatedDetails.getRegion()
        );
        
        return product;
    }
}
