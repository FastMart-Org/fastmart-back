package com.org.FastSmart.identity.controller;

import java.time.Duration;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.org.FastSmart.identity.dto.AuthResponse;
import com.org.FastSmart.identity.dto.CsrfResponse;
import com.org.FastSmart.identity.dto.LoginRequest;
import com.org.FastSmart.identity.dto.RegisterRequest;
import com.org.FastSmart.identity.service.IdentityService;
import com.org.FastSmart.identity.service.IssuedTokens;
import com.org.FastSmart.identity.service.JwtTokenService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private static final String REFRESH_COOKIE = "fastmart_refresh";

	private final IdentityService identity;
	private final JwtTokenService jwtTokens;
	private final boolean secureCookies;

	public AuthController(IdentityService identity, JwtTokenService jwtTokens,
			@Value("${app.cookie.secure:true}") boolean secureCookies) {
		this.identity = identity;
		this.jwtTokens = jwtTokens;
		this.secureCookies = secureCookies;
	}

	@GetMapping("/csrf")
	public CsrfResponse csrf(CsrfToken csrfToken) {
		return new CsrfResponse(csrfToken.getToken());
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
		return issue(identity.register(request), response);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
		return issue(identity.login(request), response);
	}

	@PostMapping("/refresh")
	public AuthResponse refresh(@CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken,
			HttpServletResponse response) {
		return issue(identity.refresh(refreshToken), response);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken,
			HttpServletResponse response) {
		identity.logout(refreshToken);
		response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString());
		return ResponseEntity.noContent().build();
	}

	private AuthResponse issue(IssuedTokens issued, HttpServletResponse response) {
		response.addHeader(HttpHeaders.SET_COOKIE,
				refreshCookie(issued.refreshToken(), jwtTokens.refreshTokenTtl()).toString());
		return issued.response();
	}

	private ResponseCookie refreshCookie(String value, Duration maxAge) {
		return ResponseCookie.from(REFRESH_COOKIE, value)
				.httpOnly(true)
				.secure(secureCookies)
				.sameSite("Strict")
				.path("/api/v1/auth")
				.maxAge(maxAge)
				.build();
	}
}
