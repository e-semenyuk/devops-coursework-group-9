package com.napier.group9;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/**
 * Formats the PB-32 five-language population report for command-line output.
 *
 * <p>Displays each required language together with the estimated number
 * of speakers and its percentage of the world population.</p>
 */
public final class LanguagePopulationFormatter {
    private LanguagePopulationFormatter() {
    }

    /**
     * Writes the formatted language population report to the supplied output stream.
     *
     * @param languages language population records to display
     * @param output destination for the formatted report
     */
    public static void print(List<LanguagePopulation> languages, PrintStream output) {
        if (languages.isEmpty()) {
            output.println("No language population data found.");
            return;
        }

        output.println("Language | Speakers | World population %");

        for (LanguagePopulation language : languages) {
            output.printf(Locale.ROOT, "%s | %,d | %s%n",
                    language.language(),
                    language.speakers(),
                    language.worldPercentage());
        }
    }
}