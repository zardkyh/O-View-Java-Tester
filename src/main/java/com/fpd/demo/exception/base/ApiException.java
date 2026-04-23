package com.fpd.demo.exception.base;

import com.fpd.demo.constant.ApiError;
import lombok.Getter;

public class ApiException extends Exception {
	@Getter
	private ApiError error;

	public ApiException() {
		this(ApiError.ERROR, null);
	}

	public ApiException(ApiError error) {
		this(error, null);
	}

	public ApiException(ApiError error, String message) {
		super(message);
		this.error = error;
	}
}
