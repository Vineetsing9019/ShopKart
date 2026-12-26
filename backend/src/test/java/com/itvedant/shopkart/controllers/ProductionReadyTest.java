package com.itvedant.shopkart.controllers;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.repositories.CartRepository;
import com.itvedant.shopkart.repositories.ProductRepository;

/**
 * Checks the "production" parts: health check, security headers, request id,
 * Flyway migrations and the paged product search.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductionReadyTest {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private ProductRepository products;
	@Autowired
	private CartRepository carts;
	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void setUp() {
		carts.deleteAll();
		products.deleteAll();
		// 5 products, prices 100 to 500
		for (int i = 1; i <= 5; i++) {
			Product p = new Product();
			p.setName("Item " + i);
			p.setCategory(i <= 3 ? "Audio" : "Laptop");
			p.setPrice(i * 100);
			products.save(p);
		}
	}

	// ---------- health ----------

	@Test
	void healthSaysTheAppAndTheDatabaseAreUp() throws Exception {
		mvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.components.db.status").value("UP"));
	}

	@Test
	void otherActuatorPagesAreNotOpen() throws Exception {
		mvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
		mvc.perform(get("/actuator/beans")).andExpect(status().isNotFound());
	}

	// ---------- headers ----------

	@Test
	void everyReplyHasTheSecurityHeaders() throws Exception {
		mvc.perform(get("/categories").secure(true))
				.andExpect(status().isOk())
				.andExpect(header().string("X-Content-Type-Options", "nosniff"))
				.andExpect(header().string("X-Frame-Options", "DENY"))
				.andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
				.andExpect(header().string("Strict-Transport-Security", "max-age=31536000 ; includeSubDomains"));
	}

	@Test
	void everyReplyHasARequestId() throws Exception {
		// a new id is made when the caller sends none
		mvc.perform(get("/categories"))
				.andExpect(header().string("X-Request-Id", matchesPattern("[0-9a-f]{8}")));
		// the caller's own id is kept
		mvc.perform(get("/categories").header("X-Request-Id", "abc-123"))
				.andExpect(header().string("X-Request-Id", "abc-123"));
		// a strange id is replaced
		mvc.perform(get("/categories").header("X-Request-Id", "bad id <script>"))
				.andExpect(header().string("X-Request-Id", matchesPattern("[0-9a-f]{8}")));
	}

	// ---------- Flyway ----------

	@Test
	void flywayMadeTheTablesAndTheIndexes() {
		Integer done = jdbc.queryForObject(
				"select count(*) from \"flyway_schema_history\" where \"success\" = true", Integer.class);
		org.assertj.core.api.Assertions.assertThat(done).isGreaterThanOrEqualTo(2);

		Integer indexes = jdbc.queryForObject(
				"select count(*) from information_schema.indexes where upper(index_name) in "
						+ "('IDX_PRODUCT_CATEGORY','IDX_PRODUCT_PRICE','IDX_PRODUCT_NAME')", Integer.class);
		org.assertj.core.api.Assertions.assertThat(indexes).isEqualTo(3);
	}

	// ---------- pages ----------

	@Test
	void searchWithoutPageStillGivesTheWholeList() throws Exception {
		mvc.perform(get("/search-products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(5)));
	}

	@Test
	void searchWithPageGivesOnePage() throws Exception {
		mvc.perform(get("/search-products").param("page", "0").param("size", "2").param("sort", "DESC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].price", contains(500, 400)))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalElements").value(5))
				.andExpect(jsonPath("$.totalPages").value(3))
				.andExpect(jsonPath("$.last").value(false));

		mvc.perform(get("/search-products").param("page", "2").param("size", "2").param("sort", "DESC"))
				.andExpect(jsonPath("$.content[*].price", contains(100)))
				.andExpect(jsonPath("$.last").value(true));
	}

	@Test
	void pageKeepsTheFiltersAndCanSortByName() throws Exception {
		mvc.perform(get("/search-products").param("page", "0").param("size", "10")
				.param("category", "Audio").param("sortBy", "name").param("sort", "DESC"))
				.andExpect(jsonPath("$.totalElements").value(3))
				.andExpect(jsonPath("$.content[*].name", contains("Item 3", "Item 2", "Item 1")));
	}

	@Test
	void pageSizeIsKeptBetween1And50AndAnUnknownSortColumnFallsBackToPrice() throws Exception {
		mvc.perform(get("/search-products").param("page", "0").param("size", "9999"))
				.andExpect(jsonPath("$.size").value(50));
		mvc.perform(get("/search-products").param("page", "-4").param("size", "0"))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(1));
		// "password" is not a product column a caller may sort by: price is used instead, no error
		mvc.perform(get("/search-products").param("page", "0").param("sortBy", "password").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].price").value(100));
	}
}
