 package com.project.ecommerce.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.project.ecommerce.model.Customer;
import com.project.ecommerce.model.Seller;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.repository.CustomerRepository;
import com.project.ecommerce.repository.SellerRepository;
import com.project.ecommerce.repository.SessionRepository;

import jakarta.transaction.Transactional;


//AuthService session-token based authentication for Customers & Sellers
@Service
public class AuthService {
	
    @Autowired
	private  CustomerRepository customerRepo;
    @Autowired
    private  SellerRepository sellerRepo;
    @Autowired
    private  SessionRepository tokenRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    


    //Attempt login for a Customer identified by mobile
    public String loginCustomer(String mobile, String password) {
		Customer c = customerRepo.findByMobile(mobile)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile/password"));
		// Verify the raw password against the stored BCrypt hash
		if (!passwordEncoder.matches(password, c.getPasswordHash()))
		throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile/password");
	
		// Create a new session token bound to role
		SessionToken token = buildToken(UserRole.CUSTOMER, c.getId());
		tokenRepo.save(token);
		return token.getToken();
	}


    //Attempt login for a Seller identified by mobile.
    public String loginSeller(String mobile, String password) {
		Seller s = sellerRepo.findByMobile(mobile)
		.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile/password"));
		if (!passwordEncoder.matches(password, s.getPasswordHash()))
		throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile/password");
	
	

		
		SessionToken token = buildToken(UserRole.SELLER, s.getId());
		tokenRepo.save(token);
		return token.getToken();
	}

    //Build a new session token object with role, subject id, and time bounds.
    
	private SessionToken buildToken(UserRole role, Long userId) {
		SessionToken token = new SessionToken();
		token.setToken(UUID.randomUUID().toString());
		token.setRole(role);
		token.setUserId(userId);
		token.setCreatedAt(Instant.now());
		token.setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
		return token;
	}

	//Invalidate a session token (logout).

    @Transactional
    public void logout(String tokenStr) {
		long deleted = tokenRepo.deleteByToken(tokenStr);
		if (deleted == 0) {
		throw new ResponseStatusException(HttpStatus.NOT_FOUND, "token already invalid");
	}
	}

    //Returns the SessionToken entity for authorization checks.
	public SessionToken validateToken(String tokenStr) {
		return tokenRepo.findByToken(tokenStr)
		.filter(t -> t.getExpiresAt().isAfter(Instant.now()))
		.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token"));
		}
}
