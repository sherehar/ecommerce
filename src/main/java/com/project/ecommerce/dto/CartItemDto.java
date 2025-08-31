 package com.project.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;





public class CartItemDto {
	//CartItemDto — request body for adding/updating a line item in the cart
	//Validated via Bean Validation (Jakarta Validation) at controller layer with @Valid.
	//Uses wrapper types (Long/Integer) so nullability is detectable by validators.
	
	 @NotNull private Long productId;
	 @NotNull @Min(1) private Integer quantity;
	 
	 public Long getProductId() {
		 return productId;
	 }
	 public void setProductId(Long productId) {
		 this.productId = productId;
	 }
	 public Integer getQuantity() {
		 return quantity;
	 }
	 public void setQuantity(Integer quantity) {
		 this.quantity = quantity;
	 }
}
