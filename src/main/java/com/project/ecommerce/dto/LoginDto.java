 package com.project.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

//request body for logging in
public class LoginDto {
	 	@NotBlank(message = "mobile is required")
	 	private String mobile;
	 	@NotBlank(message = "password is required")
	    private String password;

	    public LoginDto() {}
	    public LoginDto(String mobile, String password) {
	        this.mobile = mobile; this.password = password;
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
