package ru.otus.spring.server.dto;

public record Country(String name, String alpha2Code, String alpha3Code, String capital, String region) {
}
