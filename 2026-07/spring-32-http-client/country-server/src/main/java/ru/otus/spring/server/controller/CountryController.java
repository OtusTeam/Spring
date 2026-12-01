package ru.otus.spring.server.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.otus.spring.server.dto.ApiError;
import ru.otus.spring.server.dto.Country;
import ru.otus.spring.server.service.CountryRepository;

@Slf4j
@RestController
@RequestMapping("/v2")
@RequiredArgsConstructor
public class CountryController {

	private final CountryRepository repository;

	@GetMapping("/all")
	public List<Country> all() {
		log.info("GET /v2/all");
		return repository.findAll();
	}

	@GetMapping("/alpha/{code}")
	public ResponseEntity<?> byCode(@PathVariable String code) {
		log.info("GET /v2/alpha/{}", code);
		return repository.findByCode(code)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(ApiError.of("404_not_found", "Country with code " + code + " not found")));
	}
}
