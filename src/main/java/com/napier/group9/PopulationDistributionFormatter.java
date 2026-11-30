package com.napier.group9;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Formats population-distribution report results for command-line output.
 *
 * <p>Displays total, city, and non-city population values together with
 * derived percentages. A warning is printed when the source data contains
 * inconsistent city and country population totals.</p>
 */
public final class PopulationDistributionFormatter {
    private PopulationDistributionFormatter() {
    }

    /**
     * Writes a formatted population-distribution report to the supplied output stream.
     *
     * @param groups population-distribution records to display
     * @param output destination for the formatted report
     */
    public static void print(List<PopulationDistribution> groups, PrintStream output) {
        if (groups.isEmpty()) {
            output.println("No population data found.");
            return;
        }
        output.println("Name | Total population | City population | City % | Non-city population | Non-city %");
        for (PopulationDistribution group : groups) {
            output.printf(Locale.ROOT, "%s | %,d | %,d | %s | %,d | %s%n",
                    group.name(), group.totalPopulation(), group.cityPopulation(), group.cityPercentage(),
                    group.nonCityPopulation(), group.nonCityPercentage());
        }
        // City counts can exceed country totals in the source data.
        for (PopulationDistribution group : groups) {
            if (group.cityPopulation() > group.totalPopulation()) {
                output.printf("Warning: %s has city population greater than its country total; "
                        + "derived figures reflect inconsistent source data.%n", group.name());
            }
        }
    }
}
