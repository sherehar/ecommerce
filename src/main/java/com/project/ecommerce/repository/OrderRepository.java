package com.project.ecommerce.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.ecommerce.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByCustomerId(Long customerId);
	List<Order> findByPlacedAtBetween(Instant start, Instant end);
}
