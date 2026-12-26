package com.itvedant.shopkart.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
			description = "Every filter is optional: category (exact), name (contains), maxPrice, and sort (ASC or DESC, by price). Add page (and size, sortBy) to get one page: { content, page, size, totalElements, totalPages, last }.")
	@GetMapping("/search-products")
	public ResponseEntity<?> getProductsByCriteria(
			@Parameter(description = "Exact category, e.g. Laptop") @RequestParam(name="category", required = false)  String category,
			@Parameter(description = "Part of the product name") @RequestParam(name="name", required = false)  String name,
			@Parameter(description = "Highest price in rupees") @RequestParam(name="maxPrice", required = false)  Integer maxPrice,
			@Parameter(description = "ASC or DESC") @RequestParam(name="sort", required = false)  String sortDirection,
			@Parameter(description = "Column to sort by: price (default), name or id. Used with page") @RequestParam(name="sortBy", required = false)  String sortBy,
			@Parameter(description = "Page number, starting at 0. Leave it out to get the whole list") @RequestParam(name="page", required = false)  Integer page,
			@Parameter(description = "Products per page (1 to 50)") @RequestParam(name="size", defaultValue = "12")  int size
			){
		if (page == null) {
			// no page asked: the whole list, as before
			List<Product> requiredProducts = service.getProductsByCriteria(category, name,maxPrice,sortDirection);
			return new ResponseEntity<>(requiredProducts, HttpStatus.OK);
		}
		Page<Product> result = service.getProductsPage(category, name, maxPrice, sortBy, sortDirection, page, size);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("content", result.getContent());
		body.put("page", result.getNumber());
		body.put("size", result.getSize());
		body.put("totalElements", result.getTotalElements());
		body.put("totalPages", result.getTotalPages());
		body.put("last", result.isLast());
		return new ResponseEntity<>(body, HttpStatus.OK);
	}
}
