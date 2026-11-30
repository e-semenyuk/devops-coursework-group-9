package com.napier.group9;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents population-distribution data for a geographic area.
 *
 * @param name geographic area name
 * @param totalPopulation total population of the area
 * @param cityPopulation population living in cities
 */
public record PopulationDistribution(String name, long totalPopulation, long cityPopulation) {
    /**
     * Calculates the population not living in cities.
     *
     * @return non-city population
     */
    public long nonCityPopulation() {
        return totalPopulation - cityPopulation;
    }
    /**
     * Returns the percentage of the total population living in cities.
     *
     * @return formatted city-population percentage, or {@code N/A} when
     *         the total population is zero
     */
    public String cityPercentage() {
        return percentage(cityPopulation);
    }
    /**
     * Returns the percentage of the total population not living in cities.
     *
     * @return formatted non-city population percentage, or {@code N/A} when
     *         the total population is zero
     */
    public String nonCityPercentage() {
        return percentage(nonCityPopulation());
    }
    /**
     * Calculates a percentage of the total population using two decimal places.
     *
     * @param population population value used in the calculation
     * @return formatted percentage, or {@code N/A} when the total population is zero
     */

    private String percentage(long population) {
        if (totalPopulation == 0) {
            return "N/A";
        }
        return BigDecimal.valueOf(population).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalPopulation), 2, RoundingMode.HALF_UP)
                .toPlainString() + "%";
    }
}
