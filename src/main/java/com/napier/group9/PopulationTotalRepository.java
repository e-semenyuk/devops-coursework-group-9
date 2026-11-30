package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Repository for population-total reports across supported geographic areas.
 *
 * <p>Executes parameterised SQL queries against the world database and returns
 * results as {@link PopulationTotal} values. Geographic filters are validated
 * before database access, and unmatched areas are represented by
 * {@link Optional#empty()}.</p>
 */
public final class PopulationTotalRepository {
    private final ConnectionFactory connections;
    /**
     * Creates a repository using the supplied database configuration.
     *
     * @param config database connection configuration
     */
    public PopulationTotalRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(
                config.jdbcUrl(), config.username(), config.password()));
    }

    PopulationTotalRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    /**
     * Returns the total population of a selected district.
     *
     * @param district district name
     * @return the district population, or empty when the district has no matching cities
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findByDistrict(String district) throws SQLException {
        String selectedDistrict = requireArea(district, "District");

        String sql = """
                SELECT city.District AS AreaName,
                       SUM(city.Population) AS TotalPopulation
                FROM city
                WHERE city.District = ?
                GROUP BY city.District
                """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, selectedDistrict);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(new PopulationTotal(
                        result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation")));
            }
        }
    }

    /**
     * Returns the population of a selected city.
     *
     * @param city city name
     * @return the city population, or empty when no city has the supplied name
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findByCity(String city) throws SQLException {
        String selectedCity = requireArea(city, "City");

        String sql = """
                SELECT city.Name AS AreaName,
                       city.Population AS TotalPopulation
                FROM city
                WHERE city.Name = ?
                ORDER BY city.ID ASC
                LIMIT 1
                """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, selectedCity);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(new PopulationTotal(
                        result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation")));
            }
        }
    }
    /**
     * Returns the total population of the world.
     *
     * @return the world population
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findWorldPopulation() throws SQLException {
        String sql = """
            SELECT 'World' AS AreaName,
                   SUM(country.Population) AS TotalPopulation
            FROM country
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (!result.next()) {
                return Optional.empty();
            }

            return Optional.of(new PopulationTotal(
                    result.getString("AreaName").trim(),
                    result.getLong("TotalPopulation")));
        }
    }
    /**
     * Returns the total population of a selected continent.
     *
     * @param continent continent name
     * @return the continent population, or empty when no matching countries exist
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findByContinent(String continent) throws SQLException {
        String selectedContinent = requireArea(continent, "Continent");

        String sql = """
            SELECT country.Continent AS AreaName,
                   SUM(country.Population) AS TotalPopulation
            FROM country
            WHERE country.Continent = ?
            GROUP BY country.Continent
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, selectedContinent);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(new PopulationTotal(
                        result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation")));
            }
        }
    }
    /**
     * Returns the total population of a selected region.
     *
     * @param region region name
     * @return the region population, or empty when no matching countries exist
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findByRegion(String region) throws SQLException {
        String selectedRegion = requireArea(region, "Region");

        String sql = """
            SELECT country.Region AS AreaName,
                   SUM(country.Population) AS TotalPopulation
            FROM country
            WHERE country.Region = ?
            GROUP BY country.Region
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, selectedRegion);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(new PopulationTotal(
                        result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation")));
            }
        }
    }
    /**
     * Returns the population of a selected country.
     *
     * @param country country name
     * @return the country population, or empty when no matching country exists
     * @throws SQLException if the database query fails
     */
    public Optional<PopulationTotal> findByCountry(String country) throws SQLException {
        String selectedCountry = requireArea(country, "Country");

        String sql = """
            SELECT country.Name AS AreaName,
                   country.Population AS TotalPopulation
            FROM country
            WHERE country.Name = ?
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, selectedCountry);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(new PopulationTotal(
                        result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation")));
            }
        }
    }
    /**
     * Validates and normalises a geographic filter before it is used in a query.
     *
     * @param area supplied geographic value
     * @param label label used in validation messages
     * @return trimmed geographic value
     * @throws IllegalArgumentException if the value is null or blank
     */
    private static String requireArea(String area, String label) {
        if (area == null || area.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return area.strip();
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection open() throws SQLException;
    }
}
