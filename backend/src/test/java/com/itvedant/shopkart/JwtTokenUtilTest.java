package com.itvedant.shopkart;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.itvedant.shopkart.models.User;

class JwtTokenUtilTest {

	private static final String SECRET = "dGVzdC1zZWNyZXQta2V5LWZvci1zaG9wa2FydC10ZXN0cw==";
	private static final String OTHER_SECRET = "YW5vdGhlci1zZWNyZXQta2V5LWZvci1zaG9wa2FydC14eA==";

	private final JwtTokenUtil util = new JwtTokenUtil(SECRET);

	private User user() {
		User u = new User();
		u.setId(42);
		u.setUsername("ravi");
		u.setEmail("ravi@mail.com");
		u.setRoles(List.of("ROLE_USER"));
		return u;
	}

	@Test
	void generatedTokenIsValidAndCarriesTheUser() {
		String token = util.generateToken(user());

		assertThat(util.validate(token)).isTrue();
		assertThat(util.getUsername(token)).isEqualTo("ravi@mail.com");
		assertThat(util.getUserid(token)).isEqualTo("42");
	}

	@Test
	void tokenSignedWithAnotherKeyIsRejected() {
		String foreignToken = new JwtTokenUtil(OTHER_SECRET).generateToken(user());

		assertThat(util.validate(foreignToken)).isFalse();
	}

	@Test
	void changedTokenIsRejected() {
		String token = util.generateToken(user());
		String[] parts = token.split("\\.");
		// swap the payload for one from a different user, keep the old signature
		User other = user();
		other.setEmail("admin@shopkart.com");
		String otherPayload = util.generateToken(other).split("\\.")[1];
		String tampered = parts[0] + "." + otherPayload + "." + parts[2];

		assertThat(util.validate(tampered)).isFalse();
	}

	@Test
	void garbageIsRejected() {
		assertThat(util.validate("not-a-jwt")).isFalse();
		assertThat(util.validate("")).isFalse();
	}
}
