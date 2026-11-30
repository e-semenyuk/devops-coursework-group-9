package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles population-distribution report commands for continent,
 * region, and country groupings.
 *
 * <p>The command validates the requested report, delegates data retrieval to
 * {@link PopulationDistributionRepository}, formats the results, and returns
 * a consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class PopulationDistributionCommand {
    private PopulationDistributionCommand() {
    }

    /**
     * Checks whether the supplied command belongs to the population-distribution reports.
     *
     * @param command command identifier or descriptive alias
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "PB-23".equals(command) || "--population-by-continent".equals(command)
                || "PB-24".equals(command) || "--population-by-region".equals(command)
                || "PB-25".equals(command) || "--population-by-country".equals(command);
    }

    /**
     * Returns the supported population-distribution command syntax.
     *
     * @return usage information for PB-23 through PB-25
     */
    static String usage() {
        return "Population distribution: PB-23 (or --population-by-continent)"
                + " | PB-24 (or --population-by-region)"
                + " | PB-25 (or --population-by-country)";
    }

    /**
     * Validates and executes a population-distribution report command.
     *
     * <p>The method selects the appropriate repository grouping, formats the
     * results, and converts database failures into a safe command exit code.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve population-distribution data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */
    static int run(String[] args, PopulationDistributionRepository repository,
                   PrintStream output, PrintStream errors) {
        if (args.length != 1 || !supports(args[0])) {
            errors.println(usage());
            return 2;
        }
        try {
            List<PopulationDistribution> groups = switch (args[0]) {
                case "PB-23", "--population-by-continent" -> repository.findByContinent();
                case "PB-24", "--population-by-region" -> repository.findByRegion();
                case "PB-25", "--population-by-country" -> repository.findByCountry();
                default -> throw new IllegalArgumentException(usage());
            };
            PopulationDistributionFormatter.print(groups, output);
            return 0;
        } catch (SQLException exception) {
            errors.println("Could not generate population distribution. Check the database connection and world data.");
            return 1;
        }
    }
}
