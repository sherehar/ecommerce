package com.project.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class UpdateQuantityDto {
	// Required cart quantity field with simple validation
	@NotNull(message = "quantity is required")
    @Min(value = 0, message = "quantity must be >= 0")
    @JsonProperty("quantity")       // ensure JSON key "quantity" binds here
    private Integer quantity;

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
