package com.itvedant.shopkart.repositories;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.ProductProjection;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RepositoryRestResource(excerptProjection = ProductProjection.class)
public interface ProductRepository extends JpaRepository<Product, Integer>,
JpaSpecificationExecutor<Product>{

	
	// SQL : select distinct CATEGORY from product;
	//JPQL "select distinct p.category from Product p"
	// rules: 1. Class name and instance variables
	// 2. use alias name e.g. 'p'
	@Query("select distinct p.category from Product p")
	public List<String> findDistinctCategories();

	// A product was added, changed or deleted: forget the saved category list,
	// so GET /categories reads it from the database again.
	@Override
	@CacheEvict(cacheNames = "categories", allEntries = true)
	<S extends Product> S save(S product);

	@Override
	@CacheEvict(cacheNames = "categories", allEntries = true)
	void deleteById(Integer id);

	@Override
	@CacheEvict(cacheNames = "categories", allEntries = true)
	void delete(Product product);

	@Override
	@CacheEvict(cacheNames = "categories", allEntries = true)
	void deleteAll();
}
