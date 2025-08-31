package com.project.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.ecommerce.model.Seller;
import com.project.ecommerce.repository.SellerRepository;

@Service
public class SellerService {
	  	@Autowired
	    private SellerRepository sellerRepo;
	  	
	  	//Create/Update
	    public Seller save(Seller s){return sellerRepo.save(s);}
	    
	    
	    //Read all
	    public List<Seller> findAll(){return sellerRepo.findAll();}
	    
	    
	    //Read (by id)
	    public Optional<Seller> findById(Long id) {
	        return sellerRepo.findById(id); 
	    }
	    //delete by id
	    public void deleteById(Long id){sellerRepo.deleteById(id);}
}
