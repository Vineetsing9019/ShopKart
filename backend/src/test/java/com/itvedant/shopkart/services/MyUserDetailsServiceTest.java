package com.itvedant.shopkart.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;

import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class MyUserDetailsServiceTest {

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private MyUserDetailsService service;

	@Test
	void loadsTheUserWithRolesAsAuthorities() {
		User dbUser = new User();
		dbUser.setId(7);
		dbUser.setUsername("admin");
		dbUser.setEmail("admin@shopkart.com");
		dbUser.setPassword("HASH");
		dbUser.setRoles(List.of("ROLE_USER", "ROLE_ADMIN"));
		when(userRepository.findByEmail("admin@shopkart.com")).thenReturn(Optional.of(dbUser));

		UserDetails details = service.loadUserByUsername("admin@shopkart.com");

		assertThat(details.getPassword()).isEqualTo("HASH");
		assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority)
				.containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
		assertThat(((User) details).getId()).isEqualTo(7);
		assertThat(((User) details).getEmail()).isEqualTo("admin@shopkart.com");
	}

	@Test
	void unknownEmailIsRejected() {
		when(userRepository.findByEmail("nobody@mail.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.loadUserByUsername("nobody@mail.com"))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("Please enter the valid email address");
	}
}
