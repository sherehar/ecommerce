package com.project.ecommerce.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.ecommerce.model.Product;
import com.project.ecommerce.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
public class ProductService {
	@Autowired private ProductRepository productRepo;
	
	//Read by id
	public Product findById(Long id)
	{return productRepo.findById(id).orElse(null);}
	
	//Create a new product.
    public Product create(Product p)
    {return productRepo.save(p);}    
    
  //Read by id
    public Product get(Long id)
    {return productRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));}
    
    //Read all
    public List<Product> getAll()
    {return productRepo.findAll();}
    
    // Read  by category
    public List<Product> getByCategory(String category)
    {return productRepo.findByCategory(category);}    
    // Read  by seller
    public List<Product> getBySeller(Long sellerId)
    {return productRepo.findBySellerId(sellerId);}    

    //update product details
    public Product update(Product incoming){
        Product existing = get(incoming.getId());
        if(incoming.getName()!=null) existing.setName(incoming.getName());
        if(incoming.getDescription()!=null) existing.setDescription(incoming.getDescription());
        if(incoming.getPrice()!=null) existing.setPrice(incoming.getPrice());
        if(incoming.getCategory()!=null) existing.setCategory(incoming.getCategory());
        existing.setQuantity(incoming.getQuantity());
        return productRepo.save(existing);
    }

    // Update quantity only
    // Transactional to ensure atomicity; consider validating non-negative values.
    @Transactional
    public Product updateQuantity(Long id, int quantity){
        Product p =  productRepo.findById(id).orElseThrow();
        p.setQuantity(quantity);   
        return productRepo.save(p);
    }

    public void delete(Long id){productRepo.deleteById(id);} 


}
