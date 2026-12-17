package com.itvedant.shopkart.controllers;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.repositories.CartRepository;
import com.itvedant.shopkart.repositories.ProductRepository;
import com.itvedant.shopkart.repositories.UserRepository;
import com.jayway.jsonpath.JsonPath;

/**
 * Runs the whole app (H2 database, real security filter chain) and calls the APIs over MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityIntegrationTest {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private UserRepository users;
	@Autowired
	private ProductRepository products;
	@Autowired
	private CartRepository carts;
	@Autowired
	private PasswordEncoder encoder;

	private int userId;
	private int productId;

	@BeforeEach
	void setUp() {
		carts.deleteAll();
		products.deleteAll();
		users.deleteAll();

		userId = saveUser("user", "user@shopkart.com", "user@123", List.of("ROLE_USER")).getId();
		saveUser("admin", "admin@shopkart.com", "admin@123", List.of("ROLE_USER", "ROLE_ADMIN"));

		productId = saveProduct("MacBook Air M4", "Laptop", 99900).getId();
		saveProduct("Apple AirPods Pro", "Audio", 24900);
		saveProduct("Beats Flex Earphones", "Audio", 4999);
	}

	// ---------- register ----------

	@Test
	void registerCreatesAUser() throws Exception {
		mvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerJson("new@shopkart.com", "pass@123", "9876543210")))
				.andExpect(status().isCreated())
				.andExpect(content().string("Registered successfully"));

		// and the new account can log in straight away
		login("new@shopkart.com", "pass@123");
	}

	@Test
	void registerWithAnEmailAlreadyUsedIs400() throws Exception {
		mvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerJson("user@shopkart.com", "pass@123", "9876543210")))
				.andExpect(status().isBadRequest())
				.andExpect(status().reason("Please register using another email"));
	}

	@Test
	void registerWithInvalidInputIs400() throws Exception {
		// bad email, password too short, mobile not 10 digits
		mvc.perform(post("/users/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerJson("not-an-email", "abc", "123")))
				.andExpect(status().isBadRequest());
	}

	// ---------- login ----------

	@Test
	void loginReturnsAJwt() throws Exception {
		mvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("user@shopkart.com", "user@123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.jwtToken").isNotEmpty());
	}

	@Test
	void loginWithWrongPasswordIs401() throws Exception {
		mvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginJson("user@shopkart.com", "wrong@123")))
				.andExpect(status().isUnauthorized());
	}

	// ---------- public APIs ----------

	@Test
	void categoriesArePublic() throws Exception {
		mvc.perform(get("/categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasItem("Laptop")))
				.andExpect(jsonPath("$", hasItem("Audio")));
	}

	@Test
	void searchFiltersByCategoryAndMaxPriceAndSortsByPrice() throws Exception {
		mvc.perform(get("/search-products").param("category", "Audio").param("sort", "ASC"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].name").value("Beats Flex Earphones"))
				.andExpect(jsonPath("$[1].name").value("Apple AirPods Pro"));

		mvc.perform(get("/search-products").param("maxPrice", "30000").param("sort", "DESC"))
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].price").value(24900));

		mvc.perform(get("/search-products").param("name", "MacBook"))
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].category").value("Laptop"));
	}

	@Test
	void userRepliesNeverContainThePasswordHash() throws Exception {
		mvc.perform(get("/users/" + userId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("user@shopkart.com"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void swaggerDocsArePublic() throws Exception {
		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("ShopKart API"))
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
	}

	// ---------- 401: no token or a bad token ----------

	@Test
	void cartWithoutATokenIs401() throws Exception {
		mvc.perform(get("/carts")).andExpect(status().isUnauthorized());
	}

	@Test
	void adminRouteWithoutATokenIs401() throws Exception {
		mvc.perform(get("/users")).andExpect(status().isUnauthorized());
	}

	@Test
	void aFakeTokenIs401() throws Exception {
		mvc.perform(get("/carts").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
				.andExpect(status().isUnauthorized());
	}

	// ---------- 403: logged in, wrong role ----------

	@Test
	void userCannotListAllUsers() throws Exception {
		String token = login("user@shopkart.com", "user@123");
		mvc.perform(get("/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void userCannotAddOrDeleteProducts() throws Exception {
		String token = login("user@shopkart.com", "user@123");
		mvc.perform(post("/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content(productJson("Hack", 1)))
				.andExpect(status().isForbidden());
		mvc.perform(delete("/products/" + productId).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	// ---------- the right role works ----------

	@Test
	void adminCanListUsersAndAddAProduct() throws Exception {
		String token = login("admin@shopkart.com", "admin@123");
		mvc.perform(get("/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk());

		mvc.perform(post("/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content(productJson("iPad Mini", 49900)))
				.andExpect(status().isCreated());

		mvc.perform(get("/categories")).andExpect(jsonPath("$", hasItem("Tablet")));
	}

	@Test
	void adminCanDeleteAProduct() throws Exception {
		String token = login("admin@shopkart.com", "admin@123");
		mvc.perform(delete("/products/" + productId).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isNoContent());

		mvc.perform(get("/categories")).andExpect(jsonPath("$", not(hasItem("Laptop"))));
	}

	@Test
	void userCanAddToCartAndSeeIt() throws Exception {
		String token = login("user@shopkart.com", "user@123");
		String cartJson = "{\"quantity\":1,\"user\":\"/users/" + userId + "\",\"product\":\"/products/" + productId + "\"}";

		mvc.perform(post("/carts").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content(cartJson))
				.andExpect(status().isCreated());

		mvc.perform(get("/users/" + userId + "/myCart").param("projection", "cartProjection"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$._embedded.carts[0].product.name").value("MacBook Air M4"));
	}

	// ---------- helpers ----------

	private String login(String email, String password) throws Exception {
		String body = mvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginJson(email, password)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.jwtToken");
	}

	private User saveUser(String name, String email, String password, List<String> roles) {
		User u = new User();
		u.setUsername(name);
		u.setEmail(email);
		u.setPassword(encoder.encode(password));
		u.setMobile("9000000000");
		u.setRoles(roles);
		return users.save(u);
	}

	private Product saveProduct(String name, String category, int price) {
		Product p = new Product();
		p.setName(name);
		p.setCategory(category);
		p.setPrice(price);
		p.setDescription(name);
		return products.save(p);
	}

	private static String registerJson(String email, String password, String mobile) {
		return "{\"username\":\"tester\",\"email\":\"" + email + "\",\"password\":\"" + password
				+ "\",\"mobile\":\"" + mobile + "\"}";
	}

	private static String loginJson(String email, String password) {
		return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
	}

	private static String productJson(String name, int price) {
		return "{\"name\":\"" + name + "\",\"category\":\"Tablet\",\"price\":" + price
				+ ",\"description\":\"test\",\"imagePath\":\"\"}";
	}
}
