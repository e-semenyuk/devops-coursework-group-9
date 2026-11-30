package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles population-total report commands for world, continent, region,
 * country, district, and city population queries.
 *
 * <p>The command validates input arguments, delegates data retrieval to
 * {@link PopulationTotalRepository}, formats the result, and returns a
 * consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class PopulationTotalCommand {
    private PopulationTotalCommand() {
    }
    /**
     * Checks whether the supplied command belongs to the population-total reports.
     *
     * @param command command identifier or descriptive alias
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "PB-26".equals(command)
                || "--population-world".equals(command)
                || "PB-27".equals(command)
                || "--population-continent".equals(command)
                || "PB-28".equals(command)
                || "--population-region".equals(command)
                || "PB-29".equals(command)
                || "--population-country".equals(command)
                || "PB-30".equals(command)
                || "--population-district".equals(command)
                || "PB-31".equals(command)
                || "--population-city".equals(command);
    }
    /**
     * Returns the supported population-total command syntax.
     *
     * @return usage information for PB-26 through PB-31
     */
    static String usage() {
        return "Population totals: PB-26 (or --population-world) | "
                + "PB-27 (or --population-continent) <continent> | "
                + "PB-28 (or --population-region) <region> | "
                + "PB-29 (or --population-country) <country> | "
                + "PB-30 (or --population-district) <district> | "
                + "PB-31 (or --population-city) <city>";
    }

    /**
     * Validates and executes a population-total command.
     *
     * <p>The method selects the appropriate repository query, formats the result,
     * and converts validation or database failures into safe command exit codes.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve population data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */

    static int run(String[] args, PopulationTotalRepository repository,
                   PrintStream output, PrintStream errors) {
        try {
            if (args.length == 0 || !supports(args[0])) {
                throw new IllegalArgumentException(usage());
            }


            Optional<PopulationTotal> total = switch (args[0]) {
                case "PB-26", "--population-world" -> {
                    if (args.length != 1) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findWorldPopulation();
                }

                case "PB-27", "--population-continent" -> {
                    if (args.length != 2) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findByContinent(args[1]);
                }

                case "PB-28", "--population-region" -> {
                    if (args.length != 2) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findByRegion(args[1]);
                }

                case "PB-29", "--population-country" -> {
                    if (args.length != 2) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findByCountry(args[1]);
                }

                case "PB-30", "--population-district" -> {
                    if (args.length != 2) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findByDistrict(args[1]);
                }

                case "PB-31", "--population-city" -> {
                    if (args.length != 2) {
                        throw new IllegalArgumentException(usage());
                    }
                    yield repository.findByCity(args[1]);
                }

                default -> throw new IllegalArgumentException(usage());
            };

            PopulationTotalFormatter.print(total, output);
            return 0;
        } catch (IllegalArgumentException exception) {
            errors.println(exception.getMessage());
            return 2;
        } catch (SQLException exception) {
            errors.println(
                    "Could not generate population total. Check the database connection and world data.");
            return 1;
        }
    }
}
