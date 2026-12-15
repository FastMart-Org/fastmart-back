package com.org.FastSmart.identity.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.org.FastSmart.identity.dto.ProfilePatchRequest;
import com.org.FastSmart.identity.dto.UserResponse;
import com.org.FastSmart.identity.service.ProfileService;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

	private final ProfileService profiles;

	public UserController(ProfileService profiles) {
		this.profiles = profiles;
	}

	@GetMapping
	public UserResponse getProfile(@AuthenticationPrincipal Jwt jwt) {
		return profiles.get(UUID.fromString(jwt.getSubject()));
	}

	@PatchMapping
	public UserResponse updateProfile(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfilePatchRequest request) {
		return profiles.update(UUID.fromString(jwt.getSubject()), request);
	}
}
