package com.org.FastSmart.identity.service;

public class RefreshTokenRejectedException extends RuntimeException {
	public RefreshTokenRejectedException() {
		super("A sessão expirou ou foi invalidada. Inicia sessão novamente.");
	}
}
