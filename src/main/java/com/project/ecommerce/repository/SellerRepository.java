package com.project.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.ecommerce.model.Seller;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByMobile(String mobile);
    Optional<Seller> findByEmail(String email);
    Optional<Seller> findById(Long id);
 
}
