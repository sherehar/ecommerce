package com.project.ecommerce.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.dto.RegisterSellerDto;
import com.project.ecommerce.model.Seller;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.repository.SellerRepository;
import com.project.ecommerce.service.AuthService;
import com.project.ecommerce.service.SellerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/seller")
public class SellerController {
		@Autowired
	    private AuthService authService;

	    @Autowired
	    private SellerService sellerService;

	    @Autowired
	    private SellerRepository sellerRepo;
	    
	
	    @Autowired 
	    private org.springframework.security.crypto.password.PasswordEncoder encoder;
	    
	    public SellerController(SellerService sellerService) {
	        this.sellerService = sellerService;
	    }

	    //Get seller with passed seller Id
	    @GetMapping("/{id}")
	    public ResponseEntity<?> getSeller(@PathVariable Long id,
	                                       @RequestHeader("X-Auth-Token") String token) {

	        return sellerService.findById(id)
	                .<ResponseEntity<?>> map(ResponseEntity::ok) .orElseGet(() -> ResponseEntity.status(404)
	                        .body(Map.of("error", "This seller does not exist")));
	    }
	    
	    //Get seller details for currently logged in seller
	    @GetMapping("/current")
	    public ResponseEntity<?> currentSeller(@RequestHeader("X-Auth-Token") String token){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","The seller token is required"));
	        }
	        Seller s = sellerRepo.findById(st.getUserId()).orElse(null);
	        return ResponseEntity.ok(s);
	    }

	    //Get all sellers
	    @GetMapping("/all")
	    public ResponseEntity<?> getAllSellers(@RequestHeader("X-Auth-Token") String token){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","seller token required"));
	        }
	        List<Seller> all = sellerService.findAll();
	        return ResponseEntity.ok(all);
	    }

	    // Adding new seller
	    @PostMapping("/add")
	    public ResponseEntity<?> registerSeller(@Valid @RequestBody RegisterSellerDto dto){
	        Seller s = new Seller();
	        s.setName(dto.getName());
	        s.setMobile(dto.getMobile());
	        s.setEmail(dto.getEmail());
	        s.setPasswordHash(encoder.encode(dto.getPassword()));
	        sellerRepo.save(s);
	        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", s.getId()));
	    }

	    //Update seller details
	    @PutMapping("/update")
	    public ResponseEntity<?> updateSeller(@RequestHeader("X-Auth-Token") String token,
	                                          @RequestBody Seller updated){
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","seller token required"));
	        }
	        Seller existing = sellerRepo.findById(st.getUserId()).orElseThrow();
	        if (updated.getName() != null)   existing.setName(updated.getName());
	        if (updated.getEmail() != null)  existing.setEmail(updated.getEmail());
	        if (updated.getMobile() != null) existing.setMobile(updated.getMobile());
	        sellerRepo.save(existing);
	        return ResponseEntity.ok(existing);
	    }

	    
	    //Update seller password
	    @PutMapping("/update/password")
	    public ResponseEntity<?> updatePassword(@RequestHeader("X-Auth-Token") String token,
	                                            @RequestBody Map<String,String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","seller token required"));
	        }

	        String newPassword = body.get("password");
	        if (newPassword == null || newPassword.isBlank()) {
	            return ResponseEntity.badRequest().body(Map.of("error","password is required"));
	        }

	        Seller existing = sellerRepo.findById(st.getUserId()).orElseThrow();
	        existing.setPasswordHash(encoder.encode(newPassword));
	        sellerRepo.save(existing);
	        return ResponseEntity.ok(Map.of("message","password updated"));
	    }

	    // Update seller mobile number
	    @PutMapping("/update/mobile")
	    public ResponseEntity<?> updateMobile(@RequestHeader("X-Auth-Token") String token,
	                                          @RequestBody Map<String, String> body) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "seller token required"));
	        }

	        if (body == null || body.get("mobile") == null) {
	            return ResponseEntity.badRequest().body(Map.of("error", "mobile required"));
	        }

	        String newMobile = body.get("mobile");
	        if (!newMobile.matches("^\\+?[0-9]{8,15}$")) {
	            return ResponseEntity.badRequest().body(Map.of("error", "invalid mobile format"));
	        }

	        var existingOpt = sellerRepo.findById(st.getUserId());
	        if (existingOpt.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "seller not found"));
	        }
	        var existing = existingOpt.get();

	        var other = sellerRepo.findByMobile(newMobile);
	        if (other.isPresent() && !other.get().getId().equals(existing.getId())) {
	            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "mobile already in use"));
	        }

	        existing.setMobile(newMobile);
	        sellerRepo.save(existing);

	        return ResponseEntity.ok(Map.of(
	                "id", existing.getId(),
	                "name", existing.getName(),
	                "email", existing.getEmail(),
	                "mobile", existing.getMobile()
	        ));
	    }

	    //Delete seller with passed id

	    @DeleteMapping("/delete/{sellerid}")
	    public ResponseEntity<?> deleteSeller(@RequestHeader("X-Auth-Token") String token,
	                                          @PathVariable("sellerid") Long sellerId) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.SELLER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "seller token required"));
	        }

	        Seller target = sellerRepo.findById(sellerId)
	                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "seller not found"));

	        // Optional safety: do not allow deleting the last remaining seller
	        long totalSellers = sellerRepo.count();
	        if (totalSellers <= 1) {
	            return ResponseEntity.status(HttpStatus.CONFLICT)
	                    .body(Map.of("error", "cannot delete the last remaining seller"));
	        }

	        try {
	            sellerRepo.delete(target);
	            return ResponseEntity.ok(Map.of("message", "seller deleted"));
	        } catch (org.springframework.dao.DataIntegrityViolationException e) {
	            return ResponseEntity.status(HttpStatus.CONFLICT)
	                    .body(Map.of("error", "cannot delete seller: still referenced by other records"));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of("error", "server error"));
	        }
	    }
}
