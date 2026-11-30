package com.napier.group9;

/**
 * Represents a population total for a selected geographic area.
 *
 * @param name geographic area name
 * @param population total population of the area
 */
public record PopulationTotal(String name, long population) {
}