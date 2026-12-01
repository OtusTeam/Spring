package ru.otus.spring.server.dto;

/**
 * Формат ошибки как у countrylayer: {"error":{"code":"...","message":"..."}}
 */
public record ApiError(Error error) {

	public record Error(String code, String message) {
	}

	public static ApiError of(String code, String message) {
		return new ApiError(new Error(code, message));
	}
}
