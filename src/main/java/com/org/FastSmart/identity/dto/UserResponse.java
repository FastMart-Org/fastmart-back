package com.org.FastSmart.identity.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.org.FastSmart.identity.entity.AccountStatus;
import com.org.FastSmart.identity.entity.UserAccount;

public record UserResponse(UUID id, String fullName, String email, String phone, AccountStatus status,
		List<String> roles, Instant createdAt, Instant updatedAt) {

	public static UserResponse from(UserAccount account) {
		return new UserResponse(
				account.getId(),
				account.getFullName(),
				account.getEmail(),
				account.getPhone(),
				account.getStatus(),
				account.getRoles().stream().map(role -> role.getName()).sorted().toList(),
				account.getCreatedAt(),
				account.getUpdatedAt());
	}
}
