package com.project.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.model.CartItem;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.repository.CartItemRepository;
import jakarta.transaction.Transactional;

@Service
public class CartService {

	@Autowired private CartItemRepository cartRepo;
	@Autowired private  ProductService productService;
	
	 public CartService(CartItemRepository cartRepo, ProductService productService) {
	        this.cartRepo = cartRepo;
	        this.productService = productService;
	    }
	 
	 
	// Returns all items for a given customer.
	 public List<CartItem> getCartItems(Long customerId) {
	        return cartRepo.findByCustomerId(customerId);
	    }
	 
	 
	// Add or increment item
	    //   If the (customerId, productId) pair already exists, increment its quantity.
	    //   Otherwise, create a new CartItem with the given quantity.
    @Transactional
    public void addItem(Long customerId, Long productId, int qty){
    	 if (qty <= 0) throw new IllegalArgumentException("quantity must be > 0");
    	 Product product = productService.get(productId);
    	 Integer stock = product.getQuantity();
         if (stock == null || stock <= 0) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product is out of stock");
         }
        cartRepo.findByCustomerIdAndProductId(customerId, productId)
                .ifPresentOrElse(ci -> { 

                         int current = ci.getQuantity() == null ? 0 : ci.getQuantity();
                         int newQty = current + qty;
                         if (newQty > stock) {
                             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock");
                         }
                         ci.setQuantity(newQty);
                         // No explicit save needed if entity is managed in this @Transactional method (dirty checking),
                         // but calling save is fine too if you prefer explicitness:
                         // cartRepo.save(ci);
                     },
                     // create new line
                     () -> {
                         if (qty > stock) {
                             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock");
                         }
                         CartItem ci = new CartItem();
                         ci.setCustomerId(customerId);
                         ci.setProductId(productId);
                         ci.setQuantity(qty);
                         cartRepo.save(ci);
                     }
                 );
         }

    //Decrement or remove item
    //  If the item exists and qty > 1, decrement by 1.
    //  If the item exists and qty <= 1, remove the item.
    @Transactional
    public String decrementOrRemove(Long customerId, Long productId) {
        Optional<CartItem> opt = cartRepo.findByCustomerIdAndProductId(customerId, productId);
        if (opt.isEmpty()) return "NOT_FOUND";

        CartItem item = opt.get();
        Integer qty = item.getQuantity() == null ? 0 : item.getQuantity();
        if (qty > 1) {
            item.setQuantity(qty - 1);
            return "The Item is DECREMENTED";
        } else {
            cartRepo.deleteByIdAndCustomerId(customerId, productId);
            return "The Item is  REMOVED";
        }
    }
    
    //(Clear the Cart) Remove all items for the given customer.
    @Transactional
    public void clearCart(Long customerId) {
        cartRepo.deleteByCustomerId(customerId);
    }
}
