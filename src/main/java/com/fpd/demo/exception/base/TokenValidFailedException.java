package com.fpd.demo.exception.base;

public class TokenValidFailedException extends RuntimeException {

	public TokenValidFailedException() {
		super("Failed to generate Token.");
	}

	private TokenValidFailedException(String message) {
		super(message);
	}
}
