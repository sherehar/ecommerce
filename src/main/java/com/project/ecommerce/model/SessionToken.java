package com.project.ecommerce.model;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sessions")
public class SessionToken {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	@Column(nullable = false, unique = true, length = 64)
	private String token;


	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private UserRole role; 

	@Column(nullable = false)
	private Long userId;


	@Column(nullable = false)
	private Instant createdAt;


	@Column(nullable = false)
	private Instant expiresAt;


	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }


	public String getToken() { return token; }
	public void setToken(String token) { this.token = token; }


	public UserRole getRole() { return role; }
	public void setRole(UserRole role) { this.role = role; }


	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }


	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }


	public Instant getExpiresAt() { return expiresAt; }
	public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
