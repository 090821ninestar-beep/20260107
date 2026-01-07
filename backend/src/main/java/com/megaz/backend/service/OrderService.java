package com.megaz.backend.service;

import com.megaz.backend.domain.Order;
import com.megaz.backend.domain.OrderStatus;
import com.megaz.backend.domain.BaseProduct;
import com.megaz.backend.domain.User;
import com.megaz.backend.repository.OrderRepository;
import com.megaz.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final UserRepository userRepository;
    
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void createOrder(String username, Long productId, int quantity, String region) {
        System.out.println("OrderService.createOrder called for " + username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        System.out.println("User found: " + user.getId());
        
        if (region == null) {
             throw new RuntimeException("Region is required for ordering");
        }

        System.out.println("Looking up product " + productId + " in " + region);
        BaseProduct product = productService.findProductByIdAndRegionWithLock(productId, region);
        if (product == null) {
            System.err.println("Product not found!");
            throw new RuntimeException("Product not found in region: " + region);
        }
        System.out.println("Product found: " + product.getName() + ", Stock: " + product.getStock());
        
        product.decreaseStock(quantity);
        System.out.println("Stock decreased.");
        
        Order order = Order.builder()
                .user(user)
                .productId(productId)
                .productRegion(region)
                .quantity(quantity)
                .status(OrderStatus.ORDERED)
                .orderDate(LocalDateTime.now())
                .build();
        
        System.out.println("Saving Order...");
        orderRepository.save(order);
        System.out.println("Order saved to DB.");
    }
    
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void cancelOrder(Long orderId, String username, boolean isAdmin) {
        // Only locking order is not enough if we don't lock product, but we lock product next.
        // Also removed findByIdWithLock for order to keep it simple, or we can add it back if specific locking needed.
        // Assuming optimistic locking or product DB lock handles stock concurrency. 
        // Re-using findById for compat with current repo.
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (!order.getUser().getUsername().equals(username) && !isAdmin) {
             throw new RuntimeException("Not authorized");
        }
        
        if (order.getStatus() == OrderStatus.CANCELED) {
            throw new RuntimeException("Already canceled");
        }
        
        BaseProduct product = productService.findProductByIdAndRegionWithLock(order.getProductId(), order.getProductRegion());
         if (product == null) {
            throw new RuntimeException("Product not found during cancellation");
        }
        
        product.increaseStock(order.getQuantity());
        
        order.cancel(product);
    }

    @Transactional
    public void deleteOrder(Long orderId, String username, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getUsername().equals(username) && !isAdmin) {
            throw new RuntimeException("Not authorized");
        }

        if (order.getStatus() != OrderStatus.CANCELED) {
            throw new RuntimeException("Only canceled orders can be deleted");
        }

        orderRepository.delete(order);
    }
    
    private void populateProductData(List<Order> orders) {
        for (Order order : orders) {
             BaseProduct p = productService.findProductByIdAndRegion(order.getProductId(), order.getProductRegion());
             if (p != null) {
                 order.setProduct(p);
             }
        }
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        populateProductData(orders);
        return orders;
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        populateProductData(orders);
        return orders;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUsername(String username) {
        List<Order> orders = orderRepository.findByUser_Username(username);
        populateProductData(orders);
        return orders;
    }
}
