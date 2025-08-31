package com.project.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterSellerDto {
	@NotBlank (message = "name is required")
	private String name;
	
	// Required + simple phone check: optional "+" then 8–15 digits
	@NotBlank(message = "mobile is required")
	@Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "invalid mobile") 
	private String mobile;
	
	@Email @NotBlank (message = "email is required")
	private String email;// Required + basic email format check
	
	@NotBlank (message = "password is required")
	@Size(min = 8) // at least 8 chars
	private String password;


	public String getName() { return name; }
	public void setName(String name) { this.name = name; }


	public String getMobile() { return mobile; }
	public void setMobile(String mobile) { this.mobile = mobile; }


	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }


	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
