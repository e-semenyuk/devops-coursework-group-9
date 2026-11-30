package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles country population report commands for world, continent,
 * and region queries, including top-N variants.
 *
 * <p>The command validates input arguments, delegates data retrieval to
 * {@link CountryPopulationRepository}, formats the result, and returns a
 * consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class CountryReportCommand {
    private CountryReportCommand() {
    }

    /**
     * Checks whether the supplied command belongs to the country reports.
     *
     * @param command command identifier or descriptive alias
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "PB-01".equals(command) || "--countries-world".equals(command)
                || "PB-02".equals(command) || "--countries-continent".equals(command)
                || "PB-03".equals(command) || "--countries-region".equals(command)
                || "PB-04".equals(command) || "--top-countries-world".equals(command)
                || "PB-05".equals(command) || "--top-countries-continent".equals(command)
                || "PB-06".equals(command) || "--top-countries-region".equals(command);
    }

    /**
     * Returns the supported country-report command syntax.
     *
     * @return usage information for PB-01 through PB-06
     */
    static String usage() {
        return "Country reports: PB-01 (or --countries-world) | "
                + "PB-02 (or --countries-continent) <continent> | "
                + "PB-03 (or --countries-region) <region> | "
                + "PB-04 (or --top-countries-world) <N> | "
                + "PB-05 (or --top-countries-continent) <continent> <N> | "
                + "PB-06 (or --top-countries-region) <region> <N>";
    }

    /**
     * Validates and executes a country population report command.
     *
     * <p>The method selects the appropriate repository query, applies any
     * requested population limit, formats the results, and converts validation
     * or database failures into command exit codes.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve country population data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */
    static int run(String[] args, CountryPopulationRepository repository,
                   PrintStream output, PrintStream errors) {
        try {
            if (args.length == 0 || !supports(args[0])) {
                throw new IllegalArgumentException(usage());
            }
            List<CountryPopulation> countries = switch (args[0]) {
                case "PB-01", "--countries-world" -> {
                    requireArguments(args, 1);
                    yield repository.findAllByPopulation();
                }
                case "PB-02", "--countries-continent" -> {
                    requireArguments(args, 2);
                    yield repository.findByContinent(args[1]);
                }
                case "PB-03", "--countries-region" -> {
                    requireArguments(args, 2);
                    yield repository.findByRegion(args[1]);
                }
                case "PB-04", "--top-countries-world" -> {
                    requireArguments(args, 2);
                    yield repository.findTopByPopulation(parseLimit(args[1]));
                }
                case "PB-05", "--top-countries-continent" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByContinent(args[1], parseLimit(args[2]));
                }
                case "PB-06", "--top-countries-region" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByRegion(args[1], parseLimit(args[2]));
                }
                default -> throw new IllegalArgumentException(usage());
            };
            CountryReportFormatter.print(countries, output);
            return 0;
        } catch (IllegalArgumentException exception) {
            errors.println(exception.getMessage());
            return 2;
        } catch (SQLException exception) {
            errors.println("Could not generate country report. Check the database connection and world data.");
            return 1;
        }
    }

    private static void requireArguments(String[] args, int count) {
        if (args.length != count) {
            throw new IllegalArgumentException(usage());
        }
    }

    private static int parseLimit(String value) {
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("N must be a positive integer between 1 and 2147483647.");
        }
    }
}
