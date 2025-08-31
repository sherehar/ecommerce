package com.project.ecommerce.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.ecommerce.model.Customer;
import com.project.ecommerce.repository.CustomerRepository;

@Service
public class CustomerService {
		@Autowired
		private CustomerRepository customerRepo;
		
		// Persists a new Customer or updates an existing one
	    public Customer save(Customer c){return customerRepo.save(c);}
	    
	    // Returns all customers.
	    public List<Customer> findAll(){return customerRepo.findAll();}
	    
	    // Read (by id)
	    public Customer findById(Long id){return customerRepo.findById(id).orElse(null);} 
	    
	    // Deletes by id.
	    public void deleteById(Long id){customerRepo.deleteById(id);} 

}
