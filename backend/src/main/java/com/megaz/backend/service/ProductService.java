package com.megaz.backend.service;

import com.megaz.backend.domain.BaseProduct;
import com.megaz.backend.domain.ProductSeoul;
import com.megaz.backend.domain.ProductVirginia;
import com.megaz.backend.repository.ProductSeoulRepository;
import com.megaz.backend.repository.ProductVirginiaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductSeoulRepository productSeoulRepository;
    private final ProductVirginiaRepository productVirginiaRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#region == null ? 'all' : #region")
    public List<BaseProduct> getAllProducts(String region) {
        List<BaseProduct> products = new ArrayList<>();

        if (region == null || region.equalsIgnoreCase("All")) {
            products.addAll(productSeoulRepository.findAll());
            products.addAll(getVirginiaProductsSafely());
        } else if (region.equalsIgnoreCase("Seoul")) {
            products.addAll(productSeoulRepository.findAll());
        } else if (region.equalsIgnoreCase("Virginia")) {
            products.addAll(getVirginiaProductsSafely());
        }

        return products;
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW, readOnly = true)
    public List<BaseProduct> getVirginiaProductsSafely() {
        try {
            return new ArrayList<>(productVirginiaRepository.findAll());
        } catch (Exception e) {
            System.out.println("Virginia table access failed (likely missing): " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void createProduct(String name, Long price, Integer stock, String imageUrl, String region, String description) {
        if ("Seoul".equalsIgnoreCase(region)) {
            ProductSeoul product = ProductSeoul.builder()
                    .name(name)
                    .price(price)
                    .stock(stock)
                    .imageUrl(imageUrl)
                    .region(region)
                    .description(description)
                    .build();
            productSeoulRepository.save(product);
        } else if ("Virginia".equalsIgnoreCase(region)) {
            ProductVirginia product = ProductVirginia.builder()
                    .name(name)
                    .price(price)
                    .stock(stock)
                    .imageUrl(imageUrl)
                    .region(region)
                    .description(description)
                    .build();
            productVirginiaRepository.save(product);
        } else {
            throw new RuntimeException("Invalid region for product creation");
        }
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void updateProduct(Long id, String name, Long price, Integer stock, String imageUrl, String region, String description) {
         if ("Seoul".equalsIgnoreCase(region)) {
            ProductSeoul product = productSeoulRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found in Seoul"));
            product.update(name, price, stock, imageUrl, region);
            // Description update if needed, BaseProduct doesn't have it in update method yet
         } else if ("Virginia".equalsIgnoreCase(region)) {
             ProductVirginia product = productVirginiaRepository.findById(id)
                     .orElseThrow(() -> new RuntimeException("Product not found in Virginia"));
             product.update(name, price, stock, imageUrl, region);
         }
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id, String region) {
        if ("Seoul".equalsIgnoreCase(region)) {
            ProductSeoul product = productSeoulRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            productSeoulRepository.delete(product);
        } else if ("Virginia".equalsIgnoreCase(region)) {
            ProductVirginia product = productVirginiaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            productVirginiaRepository.delete(product);
        }
    }

    public BaseProduct findProductByIdAndRegionWithLock(Long id, String region) {
        if ("Seoul".equalsIgnoreCase(region)) {
            return productSeoulRepository.findByIdWithLock(id).orElse(null);
        } else if ("Virginia".equalsIgnoreCase(region)) {
            return productVirginiaRepository.findByIdWithLock(id).orElse(null);
        }
        return null;
    }
    
    public BaseProduct findProductByIdAndRegion(Long id, String region) {
        if ("Seoul".equalsIgnoreCase(region)) {
            return productSeoulRepository.findById(id).orElse(null);
        } else if ("Virginia".equalsIgnoreCase(region)) {
            return productVirginiaRepository.findById(id).orElse(null);
        }
        return null;
    }
}
