package com.itvedant.shopkart.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.repositories.UserRepository;

@Service
public class MyUserDetailsService implements UserDetailsService {

	private static final Logger log = LoggerFactory.getLogger(MyUserDetailsService.class);

	@Autowired
	private UserRepository userRepository;
	
	@Override
	@Transactional
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		// db, get the user based on email
		log.debug("Loading the user for a login or a token");
		User dbUser = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Please enter the valid email address"));
		// we need to create the UserDetails object... 
		UserDetails userDetails = new User(
				dbUser.getId(),
				dbUser.getUsername(),
				dbUser.getEmail(),
				dbUser.getPassword(),
				dbUser.getMobile(),
				dbUser.getRoles(),
				dbUser.getRoles()
				.stream().map(role -> new SimpleGrantedAuthority(role))
				.toList()				
				);
		return userDetails;
	}

}
