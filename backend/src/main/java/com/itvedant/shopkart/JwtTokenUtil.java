package com.itvedant.shopkart;


import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.itvedant.shopkart.models.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

@Component
public class JwtTokenUtil {
	
	//generate the below key once at begining 
//	Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	// key: set JWT_SECRET on a server; the default is only for running on your own PC
	private final SecretKey key;

	public JwtTokenUtil(@Value("${jwt.secret:YhPCzFiJ5rYtjDgASrOBsUS9r05ZK8pR7bIbhVR7ZIs=}") String jwtSecret) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
	}
	private final String jwtIssuer = "example.com";// issuer, its optional
		
//	public JwtTokenUtil() {
//		System.out.println("KEY: "+Encoders.BASE64.encode(key.getEncoded()));
//		System.out.println();
//	}
	
	public String generateToken(User user) {
//		String id = new String(user.getId());
		return Jwts.builder()
			    // 1. Set the core unique identifier as the subject
			    .subject(String.valueOf(user.getId())) 
			    
			    // 2. Add individual, structured claims for extra data
			    .claim("username", user.getUsername())
			    .claim("email", user.getEmail())
			    .claim("roles", user.getRoles()) 
			    
			    // 3. Metadata and security
			    .issuer(jwtIssuer)
			    .issuedAt(new Date())
			    .expiration(new Date(System.currentTimeMillis() + (24 * 60 * 60 * 1000))) // 24 hours
			    .signWith(key)
			    .compact();	// encode
	}
	
	public String getUserid(String token) {
		Claims claims = Jwts.parser()
	            .verifyWith(key) // Replaces setSigningKey(key)
	            .build()
	            .parseSignedClaims(token) // Replaces parseClaimsJws(token)
	            .getPayload();
		
		return claims.getSubject();
	}
	
	public String getUsername(String token) {
		Claims claims = Jwts.parser()
	            .verifyWith(key) // Replaces setSigningKey(key)
	            .build()
	            .parseSignedClaims(token) // Replaces parseClaimsJws(token)
	            .getPayload(); // Replaces getBody()

	    return (String)claims.get("email");
	}
	
	public boolean validate(String token) {
		String errorMessage="";
		
		try {
	        Jwts.parser()
	            .verifyWith(key)             // Replaces setSigningKey(key)
	            .build()
	            .parseSignedClaims(token);   // Replaces parseClaimsJws(token)
	        return true;
	    }
		catch (SignatureException e) {
//			System.out.println("Invalid Jwt signature - %s"+e.getMessage());
			errorMessage = "Invalid Jwt signature";
		}
		catch (MalformedJwtException e) {
//			System.out.println("Invalid Jwt token - %s"+e.getMessage());
			errorMessage = "Invalid Jwt token";
		}
		catch (ExpiredJwtException e) {
//			System.out.println("Expired Jwt token - %s"+e.getMessage());
			errorMessage = "Expired Jwt token";
		}
		catch (UnsupportedJwtException e) {
//			System.out.println("Unsupported Jwt token - %s"+e.getMessage());
			errorMessage = "Unsupported Jwt token";
		}
		catch (IllegalArgumentException e) {
//			System.out.println("Jwt claims string is empty - %s"+e.getMessage());
			errorMessage = "Jwt claims string is empty";
		}
		catch (JwtException e) {
			errorMessage = "Invalid Jwt token";
		}
		// a bad or expired token is treated like no token: the request goes on without a user,
		// so a protected API answers 401 instead of a server error
		System.out.println("JWT rejected: " + errorMessage);
		return false;
	}
}
