package com.napier.group9;

/**
 * Represents a capital-city population report row.
 *
 * @param name capital city name
 * @param country country name
 * @param population capital city population
 */
public record CapitalCity(String name, String country, long population) {
}
