package com.itvedant.shopkart.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itvedant.shopkart.JwtTokenUtil;
import com.itvedant.shopkart.models.LoginDto;
import com.itvedant.shopkart.models.Token;
import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.models.UserDto;
import com.itvedant.shopkart.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

//@CrossOrigin(origins = {"http://localhost:5173"})
@Tag(name = "Auth", description = "Sign up and log in (log in returns a JWT)")
@RestController
@RequestMapping("/users")
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private JwtTokenUtil jwtTokenUtil;
	
	@Autowired
	private AuthenticationManager authenticationManager;

	@Operation(summary = "Register a new user",
			description = "Creates a normal USER account. The email must be unique; the password is stored with BCrypt.")
	@ApiResponse(responseCode = "201", description = "Registered successfully")
	@ApiResponse(responseCode = "400", description = "Invalid input or email already used")
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@RequestBody @Valid UserDto dto) {
		User user = userService.registerUser(dto);
		return new ResponseEntity<>("Registered successfully", HttpStatus.CREATED);
	}
	
	@Operation(summary = "Log in and get a JWT",
			description = "Returns { \"jwtToken\": \"...\" }. Send it as 'Authorization: Bearer <token>' (use the Authorize button above).")
	@ApiResponse(responseCode = "200", description = "Logged in, token returned")
	@ApiResponse(responseCode = "401", description = "Wrong email or password")
	@PostMapping("/login")
	public ResponseEntity<?> authenticateUser(@RequestBody LoginDto dto) {
		try {
			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(
							dto.getEmail(), dto.getPassword()));

			SecurityContextHolder.getContext().setAuthentication(authentication);
			User authUser = (User) authentication.getPrincipal();
//			System.out.println("User Controller:"+user);
			Token t = new Token();
			t.jwtToken = jwtTokenUtil.generateToken(authUser);
			return new ResponseEntity<>(t,HttpStatus.OK);
		}
		
		catch(BadCredentialsException e) {
			return new ResponseEntity<String>("Error logging in !!",HttpStatus.UNAUTHORIZED);
		}
	}
}
