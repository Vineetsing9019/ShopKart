package com.itvedant.shopkart.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.services.ProductService;

@RestController
public class ProductController {
	@Autowired
	private ProductService service;
	
	@GetMapping("/categories")
	public ResponseEntity<?> getCategories(){
		return new ResponseEntity<>(service.getAllCategories(),HttpStatus.OK);
	}
	
	@GetMapping("/search-products")
	public ResponseEntity<?> getProductsByCriteria(
			@RequestParam(name="category", required = false)  String category,
			@RequestParam(name="name", required = false)  String name,
			@RequestParam(name="maxPrice", required = false)  Integer maxPrice,
			@RequestParam(name="sort", required = false)  String sortDirection
			){
		System.out.println("Searchin Products: "+category+" "+name+" "+maxPrice+ " "+sortDirection);
		List<Product> requiredProducts = service.getProductsByCriteria(category, name,maxPrice,sortDirection);
		return new ResponseEntity<>(requiredProducts, HttpStatus.OK);
		
	}
	
	
	
	
	
	
	
	
	
	
}
