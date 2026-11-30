package com.napier.group9;

/**
 * Represents a city population report row.
 *
 * @param name city name
 * @param country country name
 * @param district district name
 * @param population city population
 */
public record CityPopulation(String name, String country, String district, long population) {
}
