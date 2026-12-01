package ru.otus.spring.server.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import ru.otus.spring.server.dto.Country;

/**
 * Справочник стран: название и коды берутся из ISO-3166 данных JDK (Locale),
 * столица и регион - из файла countries.csv (alpha2Code;capital;region).
 */
@Component
public class CountryRepository {

	private static final String DATA_FILE = "countries.csv";

	private final List<Country> countries;

	public CountryRepository() {
		Map<String, String[]> details = loadDetails();
		this.countries = Arrays.stream(Locale.getISOCountries())
				.map(code -> new Locale("", code))
				.map(locale -> {
					String[] d = details.getOrDefault(locale.getCountry(), new String[]{"", null, null});
					return new Country(locale.getDisplayCountry(Locale.ENGLISH),
							locale.getCountry(), locale.getISO3Country(), d[1], d[2]);
				})
				.sorted(Comparator.comparing(Country::name))
				.toList();
	}

	public List<Country> findAll() {
		return countries;
	}

	public Optional<Country> findByCode(String code) {
		return countries.stream()
				.filter(c -> c.alpha2Code().equalsIgnoreCase(code) || c.alpha3Code().equalsIgnoreCase(code))
				.findFirst();
	}

	private static Map<String, String[]> loadDetails() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(
				new ClassPathResource(DATA_FILE).getInputStream(), StandardCharsets.UTF_8))) {
			return reader.lines()
					.skip(1) // заголовок
					.map(line -> line.split(";", -1))
					.filter(parts -> parts.length == 3)
					.collect(Collectors.toMap(parts -> parts[0], parts -> parts, (a, b) -> a));
		} catch (IOException e) {
			throw new UncheckedIOException("Cannot read " + DATA_FILE, e);
		}
	}
}
