package com.itvedant.shopkart;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.itvedant.shopkart.models.Product;
import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.repositories.ProductRepository;
import com.itvedant.shopkart.repositories.UserRepository;

/**
 * Sample data for the online demo (profile "demo" only).
 * Creates one admin, one normal user and a few products every time the app starts.
 */
@Component
@Profile("demo")
public class DemoData implements CommandLineRunner {

	private static final String IMG = "https://cdn.dummyjson.com/product-images/";

	private final UserRepository users;
	private final ProductRepository products;
	private final PasswordEncoder encoder;

	public DemoData(UserRepository users, ProductRepository products, PasswordEncoder encoder) {
		this.users = users;
		this.products = products;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		user("admin", "admin@shopkart.com", "admin@123", List.of("ROLE_USER", "ROLE_ADMIN"));
		user("demo", "demo@shopkart.com", "demo@123", List.of("ROLE_USER"));

		product("Samsung Galaxy S25", "Electronics", 74999, IMG + "smartphones/samsung-galaxy-s10/thumbnail.webp",
				"Samsung Galaxy S25 with a bright AMOLED display, fast processor and a great triple camera.");
		product("iPhone 16", "Smartphone", 79900, "https://store.storeimages.cdn-apple.com/4668/as-images.apple.com/is/iphone-16-ultramarine-select-202409",
				"Apple iPhone 16 with A18 chip, 48MP camera and all-day battery life.");
		product("MacBook Air M4", "Laptop", 99900, IMG + "laptops/apple-macbook-pro-14-inch-space-grey/thumbnail.webp",
				"Apple MacBook Air with M4 chip, thin and light, 13-inch Retina display and long battery life.");
		product("Apple Watch Series 10", "Smartwatch", 46900, IMG + "mobile-accessories/apple-watch-series-4-gold/thumbnail.webp",
				"Apple Watch Series 10 with a bigger display, health tracking and fitness features.");
		product("Apple AirPods Pro", "Audio", 24900, IMG + "mobile-accessories/apple-airpods/thumbnail.webp",
				"Apple AirPods Pro wireless earbuds with active noise cancellation and MagSafe charging case.");
		product("Beats Flex Earphones", "Audio", 4999, IMG + "mobile-accessories/beats-flex-wireless-earphones/thumbnail.webp",
				"Wireless Beats Flex earphones with magnetic earbuds and up to 12 hours of battery.");
		product("iPad Mini", "Tablet", 49900, IMG + "tablets/ipad-mini-2021-starlight/thumbnail.webp",
				"iPad mini with an 8.3-inch Liquid Retina display, A15 chip and Apple Pencil support.");
		product("Asus Zenbook Pro Duo", "Laptop", 189990, IMG + "laptops/asus-zenbook-pro-dual-screen-laptop/thumbnail.webp",
				"Asus Zenbook Pro Duo with a second touch screen above the keyboard for creators.");
		product("Fresh Apples (1 kg)", "Fresh Veggies", 180, IMG + "groceries/apple/thumbnail.webp",
				"Crisp, juicy red apples, picked fresh and packed the same day.");
		product("Fresh Kiwi (500 g)", "Fresh Veggies", 160, IMG + "groceries/kiwi/thumbnail.webp",
				"Sweet and tangy kiwi fruit, full of vitamin C.");
		product("Annibale Colombo Sofa", "Furniture", 89999, IMG + "furniture/annibale-colombo-sofa/thumbnail.webp",
				"Three-seater sofa with soft cushions and a solid wood frame.");
		product("Bathroom Sink with Mirror", "Furniture", 15999, IMG + "furniture/wooden-bathroom-sink-with-mirror/thumbnail.webp",
				"Wooden bathroom vanity with a sink, storage and a matching mirror.");
	}

	private void user(String name, String email, String password, List<String> roles) {
		User u = new User();
		u.setUsername(name);
		u.setEmail(email);
		u.setPassword(encoder.encode(password));
		u.setMobile("9000000000");
		u.setRoles(roles);
		users.save(u);
	}

	private void product(String name, String category, int price, String image, String description) {
		Product p = new Product();
		p.setName(name);
		p.setCategory(category);
		p.setPrice(price);
		p.setImagePath(image);
		p.setDescription(description);
		products.save(p);
	}
}
