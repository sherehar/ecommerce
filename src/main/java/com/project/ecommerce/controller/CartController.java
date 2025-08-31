package com.project.ecommerce.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ecommerce.dto.CartItemDto;
import com.project.ecommerce.model.CartItem;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.service.AuthService;
import com.project.ecommerce.service.CartService;
import com.project.ecommerce.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/cart")
@Validated
public class CartController {
	 	@Autowired private CartService cartService;
	    @Autowired private AuthService authService;
	    @Autowired private ProductService productService;
	    public CartController(CartService cartService, AuthService authService) {
	        this.cartService = cartService;
	        this.authService = authService;
	    }
	    
	    //Get all items in Customer Cart
	    @GetMapping("/items")
	    public ResponseEntity<?> getCart(@RequestHeader("X-Auth-Token") String token) {
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body(Map.of("error", "customer token required"));
	        }

	        List<CartItem> items = cartService.getCartItems(st.getUserId());
	        if (items.isEmpty()) {
	            return ResponseEntity.ok(Map.of("message", "The Cart is empty"));
	        }
	        return ResponseEntity.ok(items);
	    }
	    

	    //Add item to Cart
	    @PostMapping("/add")
	    public ResponseEntity<?> addToCart(
	            @RequestHeader("X-Auth-Token") String token,
	            @Valid @RequestBody CartItemDto dto) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body(Map.of("error", "customer token required"));
	        }

	        Product prod = productService.findById(dto.getProductId());
	        if (prod == null) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(Map.of("error", "Product not found"));
	        }

	        // ✅ Use the actual field name (quantity)
	        Integer stock = prod.getQuantity();
	        if (stock == null || dto.getQuantity() > stock) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                    .body(Map.of("error", "Not enough stock available"));
	        }

	        cartService.addItem(st.getUserId(), dto.getProductId(), dto.getQuantity());
	        return ResponseEntity.ok(Map.of("message", "added"));
	    }


	    // Remove item from Cart
	    @DeleteMapping("/delete/item/{productId}")
	    public ResponseEntity<?> removeOneFromCartByProduct(
	            @RequestHeader("X-Auth-Token") String token,
	            @PathVariable Long productId) {

	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body(Map.of("error", "customer token required"));
	        }

	        String result = cartService.decrementOrRemove(st.getUserId(), productId);
	        return switch (result) {
	            case "NOT_FOUND"   -> ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(Map.of("error", "item not found in your cart"));
	            case "DECREMENTED" -> ResponseEntity.ok(Map.of("message", "quantity decremented by 1"));
	            case "REMOVED"     -> ResponseEntity.ok(Map.of("message", "item removed from cart"));
	            default            -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of("error", "server error"));
	        };
	    }

	    // Clear entire cart
	    @DeleteMapping("/clear")
	    public ResponseEntity<?> clearCart(@RequestHeader("X-Auth-Token") String token) {
	        SessionToken st = authService.validateToken(token);
	        if (st.getRole() != UserRole.CUSTOMER) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body(Map.of("error", "customer token required"));
	        }

	        cartService.clearCart(st.getUserId());
	        return ResponseEntity.ok(Map.of("message", "cart cleared"));
	    }
}
