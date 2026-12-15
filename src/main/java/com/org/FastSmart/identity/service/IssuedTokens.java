package com.org.FastSmart.identity.service;

import com.org.FastSmart.identity.dto.AuthResponse;

public record IssuedTokens(AuthResponse response, String refreshToken) {
}
