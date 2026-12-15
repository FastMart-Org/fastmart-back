package com.org.FastSmart.identity.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import com.org.FastSmart.identity.config.JwtProperties;
import com.org.FastSmart.identity.entity.UserAccount;

@Service
public class JwtTokenService {

	private final JwtEncoder encoder;
	private final JwtProperties properties;

	public JwtTokenService(JwtEncoder encoder, JwtProperties properties) {
		this.encoder = encoder;
		this.properties = properties;
	}

	public IssuedAccessToken issueAccessToken(UserAccount user) {
		Instant issuedAt = Instant.now();
		Instant expiresAt = issuedAt.plus(properties.accessTokenTtl());
		List<String> roles = user.getRoles().stream().map(role -> role.getName()).sorted().toList();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("fastmart-api")
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.subject(user.getId().toString())
				.claim("roles", roles)
				.build();
		String token = encoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
		return new IssuedAccessToken(token, expiresAt);
	}

	public String newRefreshToken() {
		byte[] bytes = new byte[32];
		REFRESH_TOKEN_RANDOM.nextBytes(bytes);
		return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	public String hashRefreshToken(String token) {
		try {
			byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
					.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			return java.util.HexFormat.of().formatHex(digest);
		} catch (java.security.NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is unavailable.", exception);
		}
	}

	public Instant refreshTokenExpiry(Instant now) {
		return now.plus(properties.refreshTokenTtl());
	}

	public java.time.Duration refreshTokenTtl() {
		return properties.refreshTokenTtl();
	}

	private static final java.security.SecureRandom REFRESH_TOKEN_RANDOM = new java.security.SecureRandom();

	public record IssuedAccessToken(String value, Instant expiresAt) {
	}
}
