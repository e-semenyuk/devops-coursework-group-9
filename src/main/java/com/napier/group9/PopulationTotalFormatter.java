package com.napier.group9;

import java.io.PrintStream;
import java.util.Optional;
import java.util.Locale;

/**
 * Formats population-total report results for command-line output.
 *
 * <p>Displays the selected geographic area and its population,
 * using grouped thousands for readability.</p>
 */
public final class PopulationTotalFormatter {
    private PopulationTotalFormatter() {
    }

    /**
     * Writes a formatted population-total report to the supplied output stream.
     *
     * @param total population result to display, or empty when no data was found
     * @param output destination for the formatted report
     */
    public static void print(Optional<PopulationTotal> total, PrintStream output) {
        if (total.isEmpty()) {
            output.println("No population data found.");
            return;
        }

        PopulationTotal result = total.get();
        output.println("Name | Population");
        output.printf(Locale.US, "%s | %,d%n", result.name(), result.population());
    }
}