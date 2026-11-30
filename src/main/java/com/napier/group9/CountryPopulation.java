package com.napier.group9;

/**
 * Represents a country population report row.
 *
 * @param code country code
 * @param name country name
 * @param continent continent name
 * @param region region name
 * @param population country population
 * @param capital capital city name
 */
public record CountryPopulation(
        String code,
        String name,
        String continent,
        String region,
        long population,
        String capital) {
}
