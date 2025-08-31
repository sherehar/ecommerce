package com.project.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.ecommerce.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCustomerId(Long customerId);
    Optional<CartItem> findByCustomerIdAndProductId(Long customerId, Long productId);

    // delete exactly one item by its id, but only if owned by this customer
    int deleteByIdAndCustomerId( Long customerId, Long productId);

    // delete ALL items for this customer
    void deleteByCustomerId(Long customerId);

}
