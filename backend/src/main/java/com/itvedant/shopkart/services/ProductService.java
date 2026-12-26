package com.itvedant.shopkart.services;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.ProductSpecification;
import com.itvedant.shopkart.repositories.ProductRepository;

@Service
public class ProductService {

	private static final Logger log = LoggerFactory.getLogger(ProductService.class);
	/** the only columns a caller may sort by */
	private static final Set<String> SORT_FIELDS = Set.of("price", "name", "id");
	public static final int MAX_PAGE_SIZE = 50;

	@Autowired
	private ProductRepository repository;

	// kept in memory (cache "categories"); cleared when a product is saved or deleted (see ProductRepository)
	@Cacheable("categories")
	public List<String> getAllCategories(){
		return repository.findDistinctCategories();
	}

	public List<Product> getProductsByCriteria(String category, String name, Integer maxPrice, String sortDirection) {
		log.debug("Searching products: category={} name={} maxPrice={} sort={}", category, name, maxPrice, sortDirection);

		Sort sort=Sort.unsorted();
		if(sortDirection != null) {
			sort = Sort.by(new Sort.Order(direction(sortDirection),"price")); // price is the sort field
		}

		List<Product> requiredProducts = repository.findAll(filter(category, name, maxPrice), sort);
		return requiredProducts;
	}

	/**
	 * The same search, one page at a time.
	 * page starts at 0; size is kept between 1 and 50; sortBy is price, name or id.
	 */
	public Page<Product> getProductsPage(String category, String name, Integer maxPrice,
			String sortBy, String sortDirection, int page, int size) {
		log.debug("Searching products: category={} name={} maxPrice={} sortBy={} sort={} page={} size={}",
				category, name, maxPrice, sortBy, sortDirection, page, size);

		String field = (sortBy != null && SORT_FIELDS.contains(sortBy)) ? sortBy : "price";
		Sort sort = (sortDirection == null && sortBy == null)
				? Sort.by("id")
				// "id" at the end keeps the order the same on every page when two prices are equal
				: Sort.by(new Sort.Order(direction(sortDirection), field)).and(Sort.by("id"));

		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
		return repository.findAll(filter(category, name, maxPrice), PageRequest.of(safePage, safeSize, sort));
	}

	private Sort.Direction direction(String sortDirection) {
		return "DESC".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
	}

	private Specification<Product> filter(String category, String name, Integer maxPrice) {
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
		return spec;
	}
}
