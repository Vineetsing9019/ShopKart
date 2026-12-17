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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Catalogue", description = "Categories and product search (public)")
@RestController
public class ProductController {
	@Autowired
	private ProductService service;

	@Operation(summary = "List all product categories")
	@GetMapping("/categories")
	public ResponseEntity<?> getCategories(){
		return new ResponseEntity<>(service.getAllCategories(),HttpStatus.OK);
	}

	@Operation(summary = "Search products",
			description = "Every filter is optional: category (exact), name (contains), maxPrice, and sort by price (ASC or DESC).")
	@GetMapping("/search-products")
	public ResponseEntity<?> getProductsByCriteria(
			@Parameter(description = "Exact category, e.g. Laptop") @RequestParam(name="category", required = false)  String category,
			@Parameter(description = "Part of the product name") @RequestParam(name="name", required = false)  String name,
			@Parameter(description = "Highest price in rupees") @RequestParam(name="maxPrice", required = false)  Integer maxPrice,
			@Parameter(description = "ASC or DESC (by price)") @RequestParam(name="sort", required = false)  String sortDirection
			){
		List<Product> requiredProducts = service.getProductsByCriteria(category, name,maxPrice,sortDirection);
		return new ResponseEntity<>(requiredProducts, HttpStatus.OK);
	}
}
