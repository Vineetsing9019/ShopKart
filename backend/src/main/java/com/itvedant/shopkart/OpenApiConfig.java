package com.itvedant.shopkart;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * Log in with POST /users/login, copy the jwtToken, click "Authorize" and paste it.
 */
@Configuration
@OpenAPIDefinition(
		info = @Info(
				title = "ShopKart API",
				version = "1.0",
				description = "E-commerce REST API: products, categories, search and cart, secured with JWT and USER / ADMIN roles.",
				contact = @Contact(name = "Vineetsing Girase", url = "https://github.com/Vineetsing9019"),
				license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")),
		security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Paste the jwtToken from POST /users/login (without the word Bearer)")
public class OpenApiConfig {
}
