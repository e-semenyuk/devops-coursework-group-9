package com.napier.group9;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Formats city population report results for command-line output.
 *
 * <p>Displays report headings and formats population values using
 * grouped thousands for readability.</p>
 */
public final class CityReportFormatter {
    private CityReportFormatter() {
    }

    /**
     * Writes a formatted city population report to the supplied output stream.
     *
     * @param cities city population records to display
     * @param output destination for the formatted report
     */
    public static void print(List<CityPopulation> cities, PrintStream output) {
        if (cities.isEmpty()) {
            output.println("No cities found.");
            return;
        }
        output.println("Name | Country | District | Population");
        for (CityPopulation city : cities) {
            output.printf(Locale.ROOT, "%s | %s | %s | %,d%n",
                    city.name(), city.country(), city.district(), city.population());
        }
    }
}
