package com.itvedant.shopkart;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.itvedant.shopkart.services.MyUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
	
	@Autowired
	private JwtTokenFilter jwtTokenFilter;
//	@Value - fetch the properties
	@Value("${cors.allowed-origins}")
    private String[] allowedOrigins;
    @Value("${cors.allowed-methods}")
    private String[] allowedMethods;
    
	@Bean
	public PasswordEncoder encoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
	    CorsConfiguration config = new CorsConfiguration();
	    config.setAllowedOrigins(List.of(allowedOrigins));
	    config.setAllowedMethods(List.of(allowedMethods));
	    config.setAllowedHeaders(List.of("*"));
	    config.setAllowCredentials(true);

	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	    source.registerCorsConfiguration("/**", config); // Applies globally, including /login & /actuator
	    return source;
	}

	@Bean
	public SecurityFilterChain configure(HttpSecurity http) throws Exception {
//		http.csrf(csrf -> csrf.disable());		
		
		http
		.csrf(csrf->csrf.disable())
		.cors(Customizer.withDefaults())
		// security headers on every reply
		.headers(headers -> headers
				.contentTypeOptions(Customizer.withDefaults())            // X-Content-Type-Options: nosniff
				.frameOptions(frame -> frame.deny())                       // X-Frame-Options: DENY
				.httpStrictTransportSecurity(hsts -> hsts                  // Strict-Transport-Security (sent on https)
						.includeSubDomains(true).maxAgeInSeconds(31536000))
				.referrerPolicy(ref -> ref.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
		.authorizeHttpRequests(auth -> 
				// API docs are public (Swagger UI and the OpenAPI JSON)
				auth.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
				.requestMatchers(HttpMethod.POST, "/products").hasRole("ADMIN")
				.requestMatchers(HttpMethod.PUT, "/products/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.DELETE, "/products/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.GET,"/users").hasRole("ADMIN")
//				.requestMatchers("/users/**/myCart").hasRole("USER")// GET
				.requestMatchers("/carts").hasRole("USER") //POST, 
				.requestMatchers("/carts/**").hasRole("USER")// PUT,DELETE
				.anyRequest()
				.permitAll()
				)
		// no token (or a bad / expired one) on a protected API: answer 401, a valid token with the wrong role: 403
		.exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
		// for db login, with Httpbasic, use below code
//		.httpBasic(Customizer.withDefaults());
		// for jwts authentication, add the filters
		.addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}
	
	// db login, 
//	@Autowired
//	private MyUserDetailsService myUserDetailsService;
	
	
	@Bean
	public AuthenticationManager authenticationManager(HttpSecurity http) 
			throws Exception {
		return http.getSharedObject(AuthenticationManagerBuilder.class).build();
	}	
}
