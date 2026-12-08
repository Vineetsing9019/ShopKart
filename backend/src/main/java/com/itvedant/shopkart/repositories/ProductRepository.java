package com.itvedant.shopkart.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.ProductProjection;

@CrossOrigin(origins = {"http://localhost:5173"})
@RepositoryRestResource(excerptProjection = ProductProjection.class)
public interface ProductRepository extends JpaRepository<Product, Integer>,
JpaSpecificationExecutor<Product>{

	
	// SQL : select distinct CATEGORY from product;
	//JPQL "select distinct p.category from Product p"
	// rules: 1. Class name and instance variables
	// 2. use alias name e.g. 'p'
	@Query("select distinct p.category from Product p")
	public List<String> findDistinctCategories();
}
