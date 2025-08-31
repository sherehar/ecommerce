package com.project.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "sellers")

public class Seller {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;


	@NotBlank
	private String name;


	@Column(unique = true, nullable = false, length = 16)
	private String mobile;


	@Email
	@Column(unique = true, nullable = false)
	private String email;


	@Column(nullable = false)
	private String passwordHash;




	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }


	public String getName() { return name; }
	public void setName(String name) { this.name = name; }


	public String getMobile() { return mobile; }
	public void setMobile(String mobile) { this.mobile = mobile; }


	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }


	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    
}
