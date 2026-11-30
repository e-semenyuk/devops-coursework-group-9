package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles the PB-32 language population report command.
 *
 * <p>The command validates the requested report, delegates data retrieval to
 * {@link LanguagePopulationRepository}, formats the results, and returns a
 * consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class LanguagePopulationCommand {
    private LanguagePopulationCommand() {
    }

    /**
     * Checks whether the supplied command belongs to the language population report.
     *
     * @param command command identifier or descriptive alias
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "PB-32".equals(command)
                || "--language-population".equals(command);
    }

    /**
     * Returns the supported language population command syntax.
     *
     * @return usage information for PB-32
     */
    static String usage() {
        return "Language population: PB-32 (or --language-population)";
    }

    /**
     * Validates and executes the language population report command.
     *
     * <p>The method retrieves the required language population data, formats the
     * results, and converts database failures into a safe command exit code.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve language population data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */
    static int run(String[] args, LanguagePopulationRepository repository,
                   PrintStream output, PrintStream errors) {
        if (args.length != 1 || !supports(args[0])) {
            errors.println(usage());
            return 2;
        }

        try {
            List<LanguagePopulation> languages = repository.findFiveLanguages();
            LanguagePopulationFormatter.print(languages, output);
            return 0;
        } catch (SQLException exception) {
            errors.println(
                    "Could not generate language population report. "
                            + "Check the database connection and world data.");
            return 1;
        }
    }
}