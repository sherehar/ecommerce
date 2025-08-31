package com.project.ecommerce.controller;

import java.util.List;
import java.util.Map;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.dto.ProductDto;
import com.project.ecommerce.dto.UpdateQuantityDto;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.repository.ProductRepository;
import com.project.ecommerce.service.AuthService;
import com.project.ecommerce.service.ProductService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/product")
@Validated
public class ProductController {
    @Autowired private ProductService productService;
    @Autowired private AuthService authService;
    @Autowired private ProductRepository productRepo;

    //Get product with given product id
    @GetMapping("/id/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id){
        Product p = productService.findById(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(p);
    }

    //Get all products
    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAll() {
        return ResponseEntity.ok(productService.getAll());
    }

    //Get product with given category
    @GetMapping(params = "category")
    public ResponseEntity<List<Product>> byCategory(@RequestParam String category) {
        return ResponseEntity.ok(productService.getByCategory(category));
    }

    //Get product of given seller id
    @GetMapping("/seller/{id}")
    public ResponseEntity<List<Product>> bySeller(@PathVariable("id") Long sellerId){
        return ResponseEntity.ok(productService.getBySeller(sellerId));
    }

    // Add a new product to database
    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestHeader("X-Auth-Token") String token,
                                 @Valid @RequestBody ProductDto dto) {
        SessionToken st = authService.validateToken(token);
        if (st.getRole() != UserRole.SELLER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "The seller token is required"));
        }
        Product p = new Product();
        p.setSellerId(st.getUserId());
        p.setName(dto.getName());
        p.setDescription(dto.getDescription());
        p.setPrice(dto.getPrice());
        p.setCategory(dto.getCategory());
        p.setQuantity(dto.getQuantity());

        p = productService.create(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    // Update the product with given product id
    @PutMapping("/update/{id}")
    @Transactional
    public ResponseEntity<?> updateProduct(@RequestHeader("X-Auth-Token") String token,
                                           @PathVariable Long id,
                                           @RequestBody Map<String, Object> body) {

        SessionToken st = authService.validateToken(token);
        if (st.getRole() != UserRole.SELLER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "The seller token is required"));
        }

        Product product = productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));

        // only allow the owner seller to edit their own product.
       
        if (!product.getSellerId().equals(st.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "cannot update product of another seller"));
        }

        // Update allowed fields if present
        if (body.containsKey("name")) product.setName((String) body.get("name"));
        if (body.containsKey("description")) product.setDescription((String) body.get("description"));
        if (body.containsKey("price")) product.setPrice(new BigDecimal(body.get("price").toString()));
        if (body.containsKey("quantity")) product.setQuantity(Integer.parseInt(body.get("quantity").toString()));

        productRepo.save(product);
        return ResponseEntity.ok(Map.of("message", "product updated", "product", product));
    }

    //Update product quantity
    @PutMapping("/update/quantity/{id}")
    public ResponseEntity<?> updateQty(@RequestHeader("X-Auth-Token") String token,
                                       @PathVariable Long id,
                                       @Valid @RequestBody UpdateQuantityDto dto) {

        SessionToken st = authService.validateToken(token);
        if (st.getRole() != UserRole.SELLER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "The seller token is required"));
        }

        // Enforce owner-only quantity updates:
        
         Product p = productRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));
         if (!p.getSellerId().equals(st.getUserId())) {
             return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "cannot update quantity of another seller's product"));
         }

        Integer q = dto.getQuantity();
        return ResponseEntity.ok(productService.updateQuantity(id, q));
    }

    //Delete product with given id
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@RequestHeader("X-Auth-Token") String token,
                                           @PathVariable("id") Long productId) {

        SessionToken st = authService.validateToken(token);
        if (st.getRole() != UserRole.SELLER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "seller token required"));
        }

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));


        // Only the owner can delete
         if (!product.getSellerId().equals(st.getUserId())) {
             return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "cannot delete product of another seller"));
         }

        try {
            productRepo.delete(product);
            return ResponseEntity.ok(Map.of("message", "product deleted"));
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "cannot delete: product is referenced elsewhere"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "server error"));
        }
    }
}
