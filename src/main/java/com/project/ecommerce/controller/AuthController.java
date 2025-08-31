package com.project.ecommerce.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ecommerce.dto.LoginDto;
import com.project.ecommerce.dto.RegisterCustomerDto;
import com.project.ecommerce.dto.RegisterSellerDto;
import com.project.ecommerce.model.Customer;
import com.project.ecommerce.model.Seller;
import com.project.ecommerce.repository.CustomerRepository;
import com.project.ecommerce.repository.SellerRepository;
import com.project.ecommerce.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/")
@Validated
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private SellerRepository sellerRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
// Register a new customer
    @PostMapping("/register/customer")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody RegisterCustomerDto dto){
    	Customer c = new Customer();
    	c.setName(dto.getName());
    	c.setMobile(dto.getMobile());
    	c.setEmail(dto.getEmail());
    	c.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
    	customerRepo.save(c);
    	return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", c.getId()));
    	}
// Logging in customer with valid mobile number & password
    @PostMapping("/login/customer")
    public ResponseEntity<?> loginCustomer(@Valid @RequestBody LoginDto dto){
    String token = authService.loginCustomer(dto.getMobile(), dto.getPassword());
    return ResponseEntity.ok(Map.of("token", token, "role", "CUSTOMER", "expiresInSeconds", 3600));
    }

// Logging out customer based on session token
    @PostMapping("/logout/customer")
    public ResponseEntity<?> logoutCustomer(@RequestHeader("X-Auth-Token") String token){
    authService.logout(token);
    return ResponseEntity.ok(Map.of("message","logged out"));
    }

// Register a new seller
    @PostMapping("/register/seller")
    public ResponseEntity<?> registerSeller(@Valid @RequestBody RegisterSellerDto dto){
    Seller s = new Seller();
    s.setName(dto.getName());
    s.setMobile(dto.getMobile());
    s.setEmail(dto.getEmail());
    s.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
    sellerRepo.save(s);
    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", s.getId()));
    }

// Logging in Seller
    @PostMapping("/login/seller")
    public ResponseEntity<?> loginSeller(@Valid @RequestBody LoginDto dto){
    String token = authService.loginSeller(dto.getMobile(), dto.getPassword());
    return ResponseEntity.ok(Map.of("token", token, "role", "SELLER", "expiresInSeconds", 3600));
    }

//Logging out Seller based on session token

    @PostMapping("/logout/seller")
    public ResponseEntity<?> logoutSeller(@RequestHeader("X-Auth-Token") String token){
    authService.logout(token);
    return ResponseEntity.ok(Map.of("message","logged out"));
    }
}
