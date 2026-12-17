package com.itvedant.shopkart.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.itvedant.shopkart.models.User;
import com.itvedant.shopkart.models.UserDto;
import com.itvedant.shopkart.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder encoder;

	@InjectMocks
	private UserService userService;

	private UserDto dto(String email) {
		UserDto dto = new UserDto();
		dto.setUsername("ravi");
		dto.setEmail(email);
		dto.setPassword("secret@1");
		dto.setMobile("9876543210");
		return dto;
	}

	@Test
	void registerSavesUserWithEncodedPassword() {
		when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(false);
		when(encoder.encode("secret@1")).thenReturn("HASHED");
		when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

		User saved = userService.registerUser(dto("ravi@mail.com"));

		assertThat(saved.getUsername()).isEqualTo("ravi");
		assertThat(saved.getEmail()).isEqualTo("ravi@mail.com");
		assertThat(saved.getMobile()).isEqualTo("9876543210");
		assertThat(saved.getPassword()).isEqualTo("HASHED");
		assertThat(saved.getRoles()).containsExactly("ROLE_USER");
	}

	@Test
	void registerIgnoresRolesSentByTheClient() {
		// someone tries to make themselves an admin from the sign-up form
		UserDto dto = dto("hacker@mail.com");
		dto.setRoles(List.of("ROLE_ADMIN"));
		when(userRepository.existsByEmail("hacker@mail.com")).thenReturn(false);
		when(encoder.encode(any())).thenReturn("HASHED");
		when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

		userService.registerUser(dto);

		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(captor.capture());
		assertThat(captor.getValue().getRoles()).containsExactly("ROLE_USER");
	}

	@Test
	void registerRejectsAnEmailThatIsAlreadyUsed() {
		when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(true);

		assertThatThrownBy(() -> userService.registerUser(dto("ravi@mail.com")))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(e -> {
					ResponseStatusException ex = (ResponseStatusException) e;
					assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
					assertThat(ex.getReason()).isEqualTo("Please register using another email");
				});

		verify(userRepository, never()).save(any());
		verify(encoder, never()).encode(any());
	}
}
