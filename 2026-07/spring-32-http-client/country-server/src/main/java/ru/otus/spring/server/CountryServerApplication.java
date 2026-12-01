package ru.otus.spring.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Локальная замена api.countrylayer.com/v2.
 * Поддерживает GET /v2/all и GET /v2/alpha/{code}?access_key=...
 * Рейт-лимит: 1 запрос в секунду на один access_key (при превышении - HTTP 429).
 */
@SpringBootApplication
public class CountryServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CountryServerApplication.class, args);
	}
}
