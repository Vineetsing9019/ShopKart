package com.itvedant.shopkart.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.repositories.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository repository;

	@InjectMocks
	private ProductService service;

	@Test
	void getAllCategoriesReturnsWhatTheRepositoryFinds() {
		when(repository.findDistinctCategories()).thenReturn(List.of("Laptop", "Audio"));

		assertThat(service.getAllCategories()).containsExactly("Laptop", "Audio");
	}

	@Test
	void searchWithoutSortIsUnsorted() {
		Sort sort = searchAndCaptureSort(null);
		assertThat(sort.isUnsorted()).isTrue();
	}

	@Test
	void searchSortsByPriceAscending() {
		Sort sort = searchAndCaptureSort("asc");
		assertThat(sort.getOrderFor("price")).isNotNull();
		assertThat(sort.getOrderFor("price").getDirection()).isEqualTo(Sort.Direction.ASC);
	}

	@Test
	void searchSortsByPriceDescendingForAnyOtherValue() {
		Sort sort = searchAndCaptureSort("DESC");
		assertThat(sort.getOrderFor("price").getDirection()).isEqualTo(Sort.Direction.DESC);
	}

	@Test
	void searchReturnsTheRepositoryResult() {
		Product p = new Product();
		p.setName("iPad Mini");
		when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(p));

		List<Product> result = service.getProductsByCriteria("Tablet", "iPad", 60000, "ASC");

		assertThat(result).containsExactly(p);
	}

	@SuppressWarnings("unchecked")
	private Sort searchAndCaptureSort(String sortDirection) {
		when(repository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

		service.getProductsByCriteria(null, null, null, sortDirection);

		ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
		verify(repository).findAll(any(Specification.class), sortCaptor.capture());
		return sortCaptor.getValue();
	}
}
