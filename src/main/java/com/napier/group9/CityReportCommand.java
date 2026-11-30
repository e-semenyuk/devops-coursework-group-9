package com.napier.group9;

import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles city population report commands for world, continent, region,
 * country, and district queries, including top-N variants.
 *
 * <p>The command validates input arguments, delegates data retrieval to
 * {@link CityPopulationRepository}, formats the results, and returns a
 * consistent exit status.</p>
 *
 * <p>Exit codes: 0 = success, 1 = database error, 2 = invalid input.</p>
 */
final class CityReportCommand {
    private CityReportCommand() {
    }

    /**
     * Checks whether the supplied command belongs to the city reports.
     *
     * @param command command identifier or descriptive alias
     * @return true when the command is supported
     */
    static boolean supports(String command) {
        return "--cities-world-population".equals(command) || "PB-07".equals(command)
                || "--cities-continent-population".equals(command) || "PB-08".equals(command)
                || "--cities-region-population".equals(command) || "PB-09".equals(command)
                || "--cities-country-population".equals(command) || "PB-10".equals(command)
                || "--cities-district-population".equals(command) || "PB-11".equals(command)
                || "--top-cities-world".equals(command) || "PB-12".equals(command)
                || "--top-cities-continent".equals(command) || "PB-13".equals(command)
                || "--top-cities-region".equals(command) || "PB-14".equals(command)
                || "--top-cities-country".equals(command) || "PB-15".equals(command)
                || "--top-cities-district".equals(command) || "PB-16".equals(command);
    }

    /**
     * Returns the supported city-report command syntax.
     *
     * @return usage information for PB-07 through PB-16
     */
    static String usage() {
        return "City reports: PB-07 (or --cities-world-population) | "
                + "PB-08 (or --cities-continent-population) <continent> | "
                + "PB-09 (or --cities-region-population) <region> | "
                + "PB-10 (or --cities-country-population) <country> | "
                + "PB-11 (or --cities-district-population) <district> | "
                + "PB-12 (or --top-cities-world) <N> | "
                + "PB-13 (or --top-cities-continent) <continent> <N> | "
                + "PB-14 (or --top-cities-region) <region> <N> | "
                + "PB-15 (or --top-cities-country) <country> <N> | "
                + "PB-16 (or --top-cities-district) <district> <N>";
    }

    /**
     * Validates and executes a city population report command.
     *
     * <p>The method selects the appropriate repository query, applies any
     * requested population limit, formats the results, and converts validation
     * or database failures into command exit codes.</p>
     *
     * @param args command-line arguments
     * @param repository repository used to retrieve city population data
     * @param output stream used for successful report output
     * @param errors stream used for validation and database error messages
     * @return 0 on success, 1 on database failure, or 2 on invalid input
     */
    static int run(String[] args, CityPopulationRepository repository,
                   PrintStream output, PrintStream errors) {
        try {
            if (args.length == 0) {
                throw new IllegalArgumentException(usage());
            }
            List<CityPopulation> cities = switch (args[0]) {
                case "PB-07", "--cities-world-population" -> {
                    requireArguments(args, 1);
                    yield repository.findAllByPopulation();
                }
                case "PB-08", "--cities-continent-population" -> {
                    requireArguments(args, 2);
                    yield repository.findByContinent(args[1]);
                }
                case "PB-09", "--cities-region-population" -> {
                    requireArguments(args, 2);
                    yield repository.findByRegion(args[1]);
                }
                case "PB-10", "--cities-country-population" -> {
                    requireArguments(args, 2);
                    yield repository.findByCountry(args[1]);
                }
                case "PB-11", "--cities-district-population" -> {
                    requireArguments(args, 2);
                    yield repository.findByDistrict(args[1]);
                }
                case "PB-12", "--top-cities-world" -> {
                    requireArguments(args, 2);
                    yield repository.findTopByPopulation(parseLimit(args[1]));
                }
                case "PB-13", "--top-cities-continent" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByContinent(args[1], parseLimit(args[2]));
                }
                case "PB-14", "--top-cities-region" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByRegion(args[1], parseLimit(args[2]));
                }
                case "PB-15", "--top-cities-country" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByCountry(args[1], parseLimit(args[2]));
                }
                case "PB-16", "--top-cities-district" -> {
                    requireArguments(args, 3);
                    yield repository.findTopByDistrict(args[1], parseLimit(args[2]));
                }
                default -> throw new IllegalArgumentException(usage());
            };
            CityReportFormatter.print(cities, output);
            return 0;
        } catch (IllegalArgumentException exception) {
            errors.println(exception.getMessage());
            return 2;
        } catch (SQLException exception) {
            errors.println("Could not generate city report. Check the database connection and world data.");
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
