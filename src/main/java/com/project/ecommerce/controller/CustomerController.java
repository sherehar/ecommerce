package com.project.ecommerce.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.model.Customer;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.repository.CustomerRepository;
import com.project.ecommerce.service.AuthService;
import com.project.ecommerce.service.CustomerService;
import com.project.ecommerce.service.OrderService;

@RestController
@RequestMapping("/customer")
public class CustomerController {
	 	@Autowired
	    private AuthService authService;

	    @Autowired
	    private CustomerService customerService;

	    @Autowired
	    private CustomerRepository customerRepo;
	    
	    @Autowired 
	    private org.springframework.security.crypto.password.PasswordEncoder encoder;
	    
	    @Autowired 
	    private OrderService orderService;

	
	    //Getting currently logged in customer
	    @GetMapping("/current")
	    public ResponseEntity<?> currentCustomer(@RequestHeader("X-Auth-Token") String token){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","not a customer token"));
	        }
	        Customer c = customerRepo.findById(st.getUserId()).orElse(null);
	        return ResponseEntity.ok(c);
	    }

	   // Getting All customers
	    @GetMapping("/all")
	    public ResponseEntity<?> getAllCustomers(@RequestHeader("X-Auth-Token") String token){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","seller token required"));
	        }
	        List<Customer> all = customerService.findAll();
	        return ResponseEntity.ok(all);
	    }

	    // Getting order history of logged in customer
	    @GetMapping("/orders")
	    public ResponseEntity<?> customerOrders(@RequestHeader("X-Auth-Token") String token) {
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	        }
	        return ResponseEntity.ok(orderService.getByCustomer(st.getUserId()));
	    }

	    // Update logged in customer
	    @PutMapping("/update")
	    public ResponseEntity<?> updateCustomer(@RequestHeader("X-Auth-Token") String token,
	                                            @RequestBody Customer updated){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","not a customer token"));
	        }
	        Customer existing = customerRepo.findById(st.getUserId()).orElseThrow();
	        // update allowed fields
	        if (updated.getName() != null) existing.setName(updated.getName());
	        if (updated.getEmail() != null) existing.setEmail(updated.getEmail());
	        if (updated.getAddress() != null) existing.setAddress(updated.getAddress());
	        if (updated.getCreditCard() != null) existing.setCreditCard(updated.getCreditCard());
	        customerRepo.save(existing);
	        return ResponseEntity.ok(existing);
	    }

	    // Update customer password
	    @PutMapping("/update/password")
	    public ResponseEntity<?> updatePassword(@RequestHeader("X-Auth-Token") String token,
	                                            @RequestBody Map<String,String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","not a customer token"));
	        }

	        String newPassword = body.get("password");
	        if (newPassword == null || newPassword.isBlank()) {
	            return ResponseEntity.badRequest().body(Map.of("error","password is required"));
	        }

	        Customer existing = customerRepo.findById(st.getUserId()).orElseThrow();
	        existing.setPasswordHash(encoder.encode(newPassword));
	        customerRepo.save(existing);
	        return ResponseEntity.ok(Map.of("message","password updated"));
	    }

	    // Update credit card details
	    @PutMapping("/update/card")
	    public ResponseEntity<?> updateCard(@RequestHeader("X-Auth-Token") String token,
	                                        @RequestBody Map<String, String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "not a customer token"));
	        }

	        String creditCard = body != null ? body.get("creditCard") : null;

	        if (creditCard == null || creditCard.isBlank()) {
	            return ResponseEntity.badRequest().body(Map.of("error", "cardNumber is required"));
	        }
	        if (!creditCard.matches("\\d{12,19}")) {
	            return ResponseEntity.badRequest().body(Map.of("error", "invalid card number format"));
	        }

	        Customer customer = customerRepo.findById(st.getUserId())
	                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));

	        customer.setCreditCard(creditCard);
	        customerRepo.save(customer);

	        return ResponseEntity.ok(Map.of("message", "card details updated"));
	    }

	    // Update customer's home address
	    @PutMapping("/update/address")
	    public ResponseEntity<?> updateAddress(@RequestHeader("X-Auth-Token") String token,
	                                           @RequestBody Map<String, String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "not a customer token"));
	        }

	        String address = body != null ? body.get("address") : null;
	        if (address == null || address.isBlank()) {
	            return ResponseEntity.badRequest().body(Map.of("error", "address is required"));
	        }

	        Customer c = customerRepo.findById(st.getUserId())
	                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));
	        c.setAddress(address);

	        customerRepo.save(c);
	        return ResponseEntity.ok(Map.of("message", "address updated"));
	    }

	    // Update email address and mobile number
	    @PutMapping("/update/credentials")
	    public ResponseEntity<?> updateCreds(@RequestHeader("X-Auth-Token") String token,
	                                         @RequestBody Map<String, String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "not a customer token"));
	        }

	        if (body == null || (body.get("email") == null && body.get("mobile") == null)) {
	            return ResponseEntity.badRequest().body(Map.of("error", "email or mobile required"));
	        }

	        String newEmail  = body.get("email");
	        String newMobile = body.get("mobile");

	        if (newEmail != null && !newEmail.isBlank()) {
	            if (!newEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
	                return ResponseEntity.badRequest().body(Map.of("error", "invalid email format"));
	            }
	        }
	        if (newMobile != null && !newMobile.isBlank()) {
	            if (!newMobile.matches("^\\+?[0-9]{8,15}$")) {
	                return ResponseEntity.badRequest().body(Map.of("error", "invalid mobile format"));
	            }
	        }

	        var existingOpt = customerRepo.findById(st.getUserId());
	        if (existingOpt.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "customer not found"));
	        }
	        var existing = existingOpt.get();

	        // Uniqueness checks
	        if (newEmail != null && !newEmail.isBlank()) {
	            var other = customerRepo.findByEmail(newEmail);
	            if (other.isPresent() && !other.get().getId().equals(existing.getId())) {
	                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "email already in use"));
	            }
	            existing.setEmail(newEmail);
	        }

	        if (newMobile != null && !newMobile.isBlank()) {
	            var other = customerRepo.findByMobile(newMobile);
	            if (other.isPresent() && !other.get().getId().equals(existing.getId())) {
	                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "mobile already in use"));
	            }
	            existing.setMobile(newMobile);
	        }

	        customerRepo.save(existing);
	        return ResponseEntity.ok(Map.of(
	                "id", existing.getId(),
	                "name", existing.getName(),
	                "email", existing.getEmail(),
	                "mobile", existing.getMobile()
	        ));
	    }

	    //Delete logged in user with valid session token
	    @DeleteMapping("/delete")
	    public ResponseEntity<?> deleteCustomer(@RequestHeader("X-Auth-Token") String token){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","not a customer token"));
	        }
	        customerService.deleteById(st.getUserId());
	        return ResponseEntity.ok(Map.of("message","customer deleted"));
	    }

	    // Delete customer's home address
	    @DeleteMapping("/delete/address")
	    public ResponseEntity<?> deleteAddress(@RequestHeader("X-Auth-Token") String token,
	                                           @RequestParam String type) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "not a customer token"));
	        }

	        Customer existing = customerRepo.findById(st.getUserId())
	                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "customer not found"));

	        if ("home".equalsIgnoreCase(type)) {
	            existing.setAddress(null);
	        } else {
	            return ResponseEntity.badRequest().body(Map.of("error", "type must be 'home'"));
	        }

	        customerRepo.save(existing);
	        return ResponseEntity.ok(Map.of("message", "address deleted", "type", type.toLowerCase()));
	    }
}
