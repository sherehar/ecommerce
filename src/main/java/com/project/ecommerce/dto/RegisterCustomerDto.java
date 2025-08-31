package com.project.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

//request body for customer signup
public class RegisterCustomerDto {
	@NotBlank (message = "name is required")
    private String name;
	
    @NotBlank (message = "email is required")
    @Email // Required + basic email format check
    private String email;
    
    // Required + simple phone check: optional "+" then 8–15 digits
    @NotBlank (message = "mobile is required")
    @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "invalid mobile")
    private String mobile;
    @NotBlank  (message = "password is required")
    @Size(min = 8) // at least 8 chars
    private String password;

    public RegisterCustomerDto() {}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
