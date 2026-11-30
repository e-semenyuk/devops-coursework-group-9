package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles capital-city population report commands for world, continent,
 * and region queries, including top-N variants.
 *
 * <p>The command validates input arguments, delegates data retrieval to
 * {@link CapitalCityRepository}, formats the results, and returns a
 * consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class CapitalReportCommand {
    private CapitalReportCommand() {
    }

    /**
     * Checks whether the supplied command belongs to the capital-city reports.
     *
     * @param command command identifier
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "--capitals-world".equals(command) || "--capitals-continent".equals(command)
                || "--capitals-region".equals(command) || "--top-capitals-world".equals(command)
                || "--top-capitals-continent".equals(command) || "--top-capitals-region".equals(command);
    }

    /**
     * Returns the supported capital-city report command syntax.
     *
     * @return usage information for capital-city reports
     */
    static String usage() {
        return "Capital reports: --capitals-world | --capitals-continent <continent>"
                + " | --capitals-region <region> | --top-capitals-world <N>"
                + " | --top-capitals-continent <continent> <N>"
                + " | --top-capitals-region <region> <N>";
    }

    /**
     * Validates and executes a capital-city population report command.
     *
     * <p>The method selects the appropriate repository query, applies any
     * requested population limit, formats the results, and converts validation
     * or database failures into command exit codes.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve capital-city population data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */
    static int run(String[] args, CapitalCityRepository repository,
                   PrintStream output, PrintStream errors) {
        try {
            if (args.length == 0) {
                throw new IllegalArgumentException(usage());
            }
            List<CapitalCity> capitals = switch (args[0]) {
                case "--capitals-world" -> {
                    requireArguments(args, 1);
                    yield repository.findAll();
                }
                case "--capitals-continent" -> {
                    requireArguments(args, 2);
                    yield repository.findByContinent(args[1]);
                }
                case "--capitals-region" -> {
                    requireArguments(args, 2);
                    yield repository.findByRegion(args[1]);
                }
                case "--top-capitals-world" -> {
                    requireArguments(args, 2);
                    yield repository.findTop(parseLimit(args[1]));
                }
                case "--top-capitals-continent" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByContinent(args[1], parseLimit(args[2]));
                }
                case "--top-capitals-region" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByRegion(args[1], parseLimit(args[2]));
                }
                default -> throw new IllegalArgumentException(usage());
            };
            CapitalReportFormatter.print(capitals, output);
            return 0;
        } catch (IllegalArgumentException exception) {
            errors.println(exception.getMessage());
            return 2;
        } catch (SQLException exception) {
            // Keep connection details out of errors.
            errors.println("Could not generate capital-city report. Check the database connection and world data.");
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
