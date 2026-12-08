package com.itvedant.shopkart.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.ProductSpecification;
import com.itvedant.shopkart.repositories.ProductRepository;

@Service
public class ProductService {
	@Autowired
	private ProductRepository repository;
	
	public List<String> getAllCategories(){
		return repository.findDistinctCategories();
	}

	public List<Product> getProductsByCriteria(String category, String name, Integer maxPrice, String sortDirection) {
		System.out.println("Searchin Products: "+category+" "+name+" "+maxPrice+ " "+sortDirection);
		
		Specification<Product> spec = Specification.unrestricted();
		// select * from Product p;
		
		if(category != null) {			
			spec = spec.and(ProductSpecification.hasCategory(category));
		}
		if(name!=null) {
			spec = spec.and(ProductSpecification.containsName(name));
		}
		if(maxPrice != null) {
			spec = spec.and(ProductSpecification.lessThanMaxPrice(maxPrice));
		}
		Sort sort=Sort.unsorted();
		if(sortDirection != null) {
			Sort.Direction dir = sortDirection.equalsIgnoreCase("ASC") ?
					             Sort.Direction.ASC :
					             Sort.Direction.DESC ;
			sort = Sort.by(new Sort.Order(dir,"price")); // price is the sort field
		}	
		
		List<Product> requiredProducts = repository.findAll(spec, sort);
		return requiredProducts;		
	}
}
