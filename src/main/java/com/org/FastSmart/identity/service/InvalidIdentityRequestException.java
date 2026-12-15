package com.org.FastSmart.identity.service;

public class InvalidIdentityRequestException extends RuntimeException {
	public InvalidIdentityRequestException(String message) {
		super(message);
	}
}
