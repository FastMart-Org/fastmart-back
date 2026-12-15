package com.org.FastSmart.identity.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.org.FastSmart.identity.dto.AuthResponse;
import com.org.FastSmart.identity.dto.LoginRequest;
import com.org.FastSmart.identity.dto.RegisterRequest;
import com.org.FastSmart.identity.dto.UserResponse;
import com.org.FastSmart.identity.entity.AccountStatus;
import com.org.FastSmart.identity.entity.RefreshToken;
import com.org.FastSmart.identity.entity.Role;
import com.org.FastSmart.identity.entity.UserAccount;
import com.org.FastSmart.identity.repository.RefreshTokenRepository;
import com.org.FastSmart.identity.repository.RoleRepository;
import com.org.FastSmart.identity.repository.UserAccountRepository;

@Service
public class IdentityService {

	private static final String CUSTOMER_ROLE = "CUSTOMER";

	private final UserAccountRepository users;
	private final RoleRepository roles;
	private final RefreshTokenRepository refreshTokens;
	private final AuthenticationManager authenticationManager;
	private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokens;

	public IdentityService(UserAccountRepository users, RoleRepository roles, RefreshTokenRepository refreshTokens,
			AuthenticationManager authenticationManager,
			org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
			JwtTokenService jwtTokens) {
		this.users = users;
		this.roles = roles;
		this.refreshTokens = refreshTokens;
		this.authenticationManager = authenticationManager;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokens = jwtTokens;
	}

	@Transactional
	public IssuedTokens register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		String phone = normalizePhone(request.phone());
		if (email == null && phone == null) {
			throw new InvalidIdentityRequestException("Indica um e-mail ou número de telefone.");
		}
		if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new InvalidIdentityRequestException("A palavra-passe não pode exceder 72 bytes.");
		}
		if ((email != null && users.existsByEmailIgnoreCase(email)) || (phone != null && users.existsByPhone(phone))) {
			throw new IdentityConflictException("Já existe uma conta com esse e-mail ou telefone.");
		}
		Role customer = roles.findById(CUSTOMER_ROLE)
				.orElseThrow(() -> new IllegalStateException("O papel CUSTOMER não existe na base de dados."));
		Instant now = Instant.now();
		UserAccount account = new UserAccount(UUID.randomUUID(), request.fullName().trim(), email, phone,
				passwordEncoder.encode(request.password()), AccountStatus.ACTIVE, now, Set.of(customer));
		users.saveAndFlush(account);
		return issueTokens(account, UUID.randomUUID());
	}

	@Transactional
	public IssuedTokens login(LoginRequest request) {
		String identifier = normalizeIdentifier(request.identifier());
		org.springframework.security.core.Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(identifier, request.password()));
		} catch (AuthenticationException exception) {
			throw new BadCredentialsException("E-mail/telefone ou palavra-passe inválidos.");
		}
		UserAccount account;
		try {
			account = users.findById(UUID.fromString(authentication.getName()))
					.filter(user -> user.getStatus() == AccountStatus.ACTIVE)
					.orElseThrow(() -> new BadCredentialsException("E-mail/telefone ou palavra-passe inválidos."));
		} catch (IllegalArgumentException exception) {
			throw new BadCredentialsException("E-mail/telefone ou palavra-passe inválidos.");
		}
		return issueTokens(account, UUID.randomUUID());
	}

	@Transactional(noRollbackFor = RefreshTokenRejectedException.class)
	public IssuedTokens refresh(String rawToken) {
		if (!StringUtils.hasText(rawToken)) {
			throw new RefreshTokenRejectedException();
		}
		Instant now = Instant.now();
		RefreshToken current = refreshTokens.findByTokenHashForUpdate(jwtTokens.hashRefreshToken(rawToken))
				.orElseThrow(RefreshTokenRejectedException::new);
		if (current.getRevokedAt() != null) {
			refreshTokens.revokeActiveFamily(current.getFamilyId(), now);
			throw new RefreshTokenRejectedException();
		}
		if (!current.getExpiresAt().isAfter(now) || current.getUser().getStatus() != AccountStatus.ACTIVE) {
			refreshTokens.revokeActiveFamily(current.getFamilyId(), now);
			throw new RefreshTokenRejectedException();
		}

		UserAccount account = current.getUser();
		UUID replacementId = UUID.randomUUID();
		current.revoke(now);
		current.setReplacedById(replacementId);
		String nextRawToken = jwtTokens.newRefreshToken();
		RefreshToken replacement = new RefreshToken(replacementId, account, current.getFamilyId(),
				jwtTokens.hashRefreshToken(nextRawToken), now, jwtTokens.refreshTokenExpiry(now));
		refreshTokens.save(current);
		refreshTokens.save(replacement);
		return issued(account, nextRawToken);
	}

	@Transactional
	public void logout(String rawToken) {
		if (!StringUtils.hasText(rawToken)) {
			return;
		}
		refreshTokens.findByTokenHashForUpdate(jwtTokens.hashRefreshToken(rawToken)).ifPresent(token -> {
			if (token.getRevokedAt() == null) {
				token.revoke(Instant.now());
				refreshTokens.save(token);
			} else {
				refreshTokens.revokeActiveFamily(token.getFamilyId(), Instant.now());
			}
		});
	}

	private IssuedTokens issueTokens(UserAccount account, UUID familyId) {
		Instant now = Instant.now();
		String rawRefreshToken = jwtTokens.newRefreshToken();
		RefreshToken refreshToken = new RefreshToken(UUID.randomUUID(), account, familyId,
				jwtTokens.hashRefreshToken(rawRefreshToken), now, jwtTokens.refreshTokenExpiry(now));
		refreshTokens.save(refreshToken);
		return issued(account, rawRefreshToken);
	}

	private IssuedTokens issued(UserAccount account, String rawRefreshToken) {
		JwtTokenService.IssuedAccessToken accessToken = jwtTokens.issueAccessToken(account);
		AuthResponse response = new AuthResponse(accessToken.value(), "Bearer", accessToken.expiresAt(), UserResponse.from(account));
		return new IssuedTokens(response, rawRefreshToken);
	}

	private static String normalizeEmail(String email) {
		return StringUtils.hasText(email) ? email.trim().toLowerCase(java.util.Locale.ROOT) : null;
	}

	private static String normalizePhone(String phone) {
		return StringUtils.hasText(phone) ? phone.trim().replaceAll("\\s+", "") : null;
	}

	private static String normalizeIdentifier(String identifier) {
		String trimmed = identifier.trim();
		return trimmed.contains("@") ? trimmed.toLowerCase(java.util.Locale.ROOT) : trimmed.replaceAll("\\s+", "");
	}
}
