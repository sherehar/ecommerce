package com.project.ecommerce.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.model.CartItem;
import com.project.ecommerce.model.Order;
import com.project.ecommerce.model.OrderItem;
import com.project.ecommerce.model.OrderStatus;
import com.project.ecommerce.model.Product;
import com.project.ecommerce.model.UserRole;
import com.project.ecommerce.repository.CartItemRepository;
import com.project.ecommerce.repository.OrderRepository;
import com.project.ecommerce.repository.ProductRepository;
import jakarta.transaction.Transactional;

@Service

public class OrderService {

	@Autowired private OrderRepository orderRepo;
	@Autowired private CartItemRepository cartRepo;
    @Autowired private ProductRepository productRepo;

    //Get an Order by id
    public Order get(Long id){
        return orderRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    //Optional fetch by id for callers 
    public Optional<Order> findById(Long id) {
        return orderRepo.findById(id);
    }
    
    //Fetch all orders.
    public List<Order> getAll(){
        return orderRepo.findAll();
    }

    //Fetch all orders for a given customer.
    public List<Order> getByCustomer(Long customerId){
        return orderRepo.findByCustomerId(customerId);
    }

    //Fetch orders placed on a specific calendar date 
    public List<Order> getByDate(LocalDate date){
        Instant start = date.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        return orderRepo.findByPlacedAtBetween(start, end);
    }
    
    //Place a new order for a customer's current cart.
    @Transactional
    public Order placeOrder(Long customerId){
        List<CartItem> items = cartRepo.findByCustomerId(customerId);
        if (items.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The cart is empty");

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.PENDING);
        order = orderRepo.save(order);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : items){
            Product p = productRepo.findById(ci.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "The product is missing"));
            
            // Validate available stock (ensure p.getQuantity() is non-null)
            if (p.getQuantity() < ci.getQuantity())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "insufficient stock for " + p.getName());

            // reduce stock
            p.setQuantity(p.getQuantity() - ci.getQuantity());
   

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setProductPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            order.getItems().add(oi);

            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        order.setTotal(total.doubleValue()); // stored as double in entity
        order = orderRepo.save(order);

        cartRepo.deleteByCustomerId(customerId);
        return order;
    }

    // Update order status based on the caller's role.
    @Transactional
    public Order updateStatus(Long orderId, UserRole role, Long userId, OrderStatus newStatus) {
        Order o = get(orderId);
        
        //Only PENDING orders are updatable
        if (o.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only pending orders can be updated");
        }

        if (role == UserRole.CUSTOMER) {
            // customer can only cancel their own orders
            if (!Objects.equals(o.getCustomerId(), userId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "cannot modify others' orders");
            }
            if (newStatus != OrderStatus.CANCELLED) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "customers can only cancel");
            }

            // restock items
            for (OrderItem oi : o.getItems()) {
            	
                productRepo.findById(oi.getProductId()).ifPresent(p ->
                        p.setQuantity(p.getQuantity() + oi.getQuantity())
                );
            }
            o.setStatus(OrderStatus.CANCELLED);
        }
        else if (role == UserRole.SELLER) {
            // sellers are admins, they can confirm pending orders
            if (newStatus != OrderStatus.CONFIRMED) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only the seller can confirm");
            }
            o.setStatus(OrderStatus.CONFIRMED);
        }
        else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "invalid role");
        }

        return orderRepo.save(o);
    }

    @Transactional
    public void cancel(Long orderId, UserRole role, Long userId){
        Order o = get(orderId);

        // customers can only cancel their own orders; admins can cancel any
        if (role == UserRole.CUSTOMER && !Objects.equals(o.getCustomerId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot cancel another customer's order");
        }

        if (o.getStatus() == OrderStatus.CANCELLED) return;

        // Restock items if cancelling from PENDING/CONFIRMED
        for (OrderItem oi : o.getItems()){
            productRepo.findById(oi.getProductId()).ifPresent(p ->
                    p.setQuantity(p.getQuantity() + oi.getQuantity())
            );
        }

        o.setStatus(OrderStatus.CANCELLED);
        orderRepo.save(o);
    }
}
