package com.napier.group9;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Formats capital-city population report results for command-line output.
 *
 * <p>Displays report headings and formats population values using
 * grouped thousands for readability.</p>
 */
public final class CapitalReportFormatter {
    private CapitalReportFormatter() {
    }

    /**
     * Writes a formatted capital-city population report to the supplied output stream.
     *
     * @param capitals capital-city population records to display
     * @param output destination for the formatted report
     */
    public static void print(List<CapitalCity> capitals, PrintStream output) {
        if (capitals.isEmpty()) {
            output.println("No capital cities found.");
            return;
        }
        output.println("Name | Country | Population");
        for (CapitalCity capital : capitals) {
            output.printf(Locale.ROOT, "%s | %s | %,d%n",
                    capital.name(), capital.country(), capital.population());
        }
    }
}
