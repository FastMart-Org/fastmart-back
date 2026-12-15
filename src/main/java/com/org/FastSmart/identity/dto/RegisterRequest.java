package com.org.FastSmart.identity.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank @Size(max = 150) String fullName,
		@Email @Size(max = 320) String email,
		@Size(max = 32) String phone,
		@NotBlank @Size(min = 12, max = 72) String password,
		@AssertTrue boolean acceptTerms) {
}
