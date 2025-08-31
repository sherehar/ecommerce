package com.project.ecommerce.controller;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.ecommerce.model.Order;
import com.project.ecommerce.model.OrderStatus;
import com.project.ecommerce.model.SessionToken;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.service.AuthService;
import com.project.ecommerce.service.OrderService;

@RestController
@RequestMapping("/order")
public class OrderController {
	@Autowired private OrderService orderService;
    @Autowired private AuthService authService;


    //Get order details with given order id
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@RequestHeader("X-Auth-Token") String token, @PathVariable Long id) {
        SessionToken st = authService.validateToken(token);

        return orderService.findById(id).map(o -> {
            // Customers can only see their own order; Admins (sellers) can see any
            if (st.getRole() == UserRole.CUSTOMER && !o.getCustomerId().equals(st.getUserId())) {
                return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
            }
            return ResponseEntity.ok(o);
        }).orElse(ResponseEntity.status(404).body(Map.of("error", "order not found")));
    }

    //Get all orders
    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAll(@RequestHeader("X-Auth-Token") String token){
        SessionToken st = authService.validateToken(token);
        if (st.getRole() == UserRole.SELLER) {
            return ResponseEntity.ok(orderService.getAll());
        }
        // CUSTOMER returns own orders
        return ResponseEntity.ok(orderService.getByCustomer(st.getUserId()));
    }

    //Gets orders placed on given date (DD-MM-YYYY)
    @GetMapping("/bydate")
    public ResponseEntity<?> byDate(
            @RequestHeader("X-Auth-Token") String token,
            @RequestParam("date") String dateParam) {

        SessionToken st = authService.validateToken(token);

        // Parse date: dd-MM-yyyy -> ISO yyyy-MM-dd -> ISO instant
        LocalDate date;
        try {
            date = LocalDate.parse(dateParam, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (Exception e1) {
            try {
                date = LocalDate.parse(dateParam); // ISO_LOCAL_DATE
            } catch (Exception e2) {
                try {
                    Instant inst = Instant.parse(dateParam);
                    date = LocalDate.ofInstant(inst, ZoneId.systemDefault());
                } catch (Exception e3) {
                    return ResponseEntity.badRequest().body(
                            Map.of("error", "invalid date",
                                   "hint", "Use dd-MM-yyyy (e.g. 14-08-2025) or yyyy-MM-dd, or an ISO instant"));
                }
            }
        }

        List<Order> allForDate = orderService.getByDate(date);

        // Seller/ADMIN sees all
        if (st.getRole() == UserRole.SELLER) {
            if (allForDate.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "no orders found on " + date));
            }
            return ResponseEntity.ok(allForDate);
        }

        // CUSTOMER sees own
        List<Order> mine = allForDate.stream()
                .filter(o -> o.getCustomerId().equals(st.getUserId()))
                .toList();

        if (mine.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "you have no orders on " + date));
        }

        return ResponseEntity.ok(mine);
    }

    // Place a new order based on cart items
    @PostMapping("/place")
    public ResponseEntity<Order> place(@RequestHeader("X-Auth-Token") String token){
        SessionToken st = authService.validateToken(token);
        if (st.getRole() != UserRole.CUSTOMER) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(orderService.placeOrder(st.getUserId()));
    }

    //Update a pending order
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable Long id,
            @RequestParam String status) {

        SessionToken st = authService.validateToken(token);

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "invalid status"));
        }

        // Update service to accept UserRole 
        Order updated = orderService.updateStatus(id, st.getRole(), st.getUserId(), newStatus);
        return ResponseEntity.ok(Map.of("message", "order updated", "status", updated.getStatus()));
    }

    //Cancel an order
    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<?> cancel(@RequestHeader("X-Auth-Token") String token, @PathVariable Long id){
        SessionToken st = authService.validateToken(token);
        // Update service to accept UserRole; if it still accepts String, use st.getRole().name()
        orderService.cancel(id, st.getRole(), st.getUserId());
        return ResponseEntity.ok(Map.of("message","order cancelled"));
    }
}
