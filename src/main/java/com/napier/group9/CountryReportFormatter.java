package com.napier.group9;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Formats country population report results for command-line output.
 *
 * <p>Displays report headings, formats population values using grouped
 * thousands, and substitutes {@code N/A} when a capital is unavailable.</p>
 */
public final class CountryReportFormatter {
    private CountryReportFormatter() {
    }

    /**
     * Writes a formatted country population report to the supplied output stream.
     *
     * @param countries country population records to display
     * @param output destination for the formatted report
     */
    public static void print(List<CountryPopulation> countries, PrintStream output) {
        if (countries.isEmpty()) {
            output.println("No countries found.");
            return;
        }
        output.println("Code | Name | Continent | Region | Population | Capital");
        for (CountryPopulation country : countries) {
            String capital = country.capital() == null || country.capital().isBlank()
                    ? "N/A" : country.capital().trim();
            output.printf(Locale.ROOT, "%s | %s | %s | %s | %,d | %s%n",
                    country.code(), country.name(), country.continent(), country.region(),
                    country.population(), capital);
        }
    }
}
