package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for country population reports.
 *
 * <p>Retrieves countries from the world database, optionally filtered by
 * continent or region, and orders results by descending population.
 * Country name and code are used as deterministic tie-breakers.</p>
 */
public final class CountryPopulationRepository {
    private final ConnectionFactory connections;
    /**
     * Creates a repository using the supplied database configuration.
     *
     * @param config database connection configuration
     */
    public CountryPopulationRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(config.jdbcUrl(), config.username(), config.password()));
    }

    CountryPopulationRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    /**
     * Returns all countries ordered by descending population.
     *
     * <p>Country name and code are used as tie-breakers to keep the
     * ordering deterministic.</p>
     *
     * @return all countries ordered by population
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findAllByPopulation() throws SQLException {
        String sql = """
                SELECT country.Code, country.Name, country.Continent, country.Region,
                       country.Population, city.Name AS CapitalName
                FROM country
                LEFT JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
                """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<CountryPopulation> countries = new ArrayList<>();
            while (result.next()) {
                countries.add(new CountryPopulation(
                        result.getString("Code").trim(),
                        result.getString("Name").trim(),
                        result.getString("Continent").trim(),
                        result.getString("Region").trim(),
                        result.getLong("Population"),
                        result.getString("CapitalName")));
            }
            return countries;
        }
    }

    /**
     * Returns the most populated countries up to the requested limit.
     *
     * @param limit maximum number of countries to return
     * @return countries ordered by descending population
     * @throws IllegalArgumentException if the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findTopByPopulation(int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("N must be a positive integer.");
        }
        String sql = """
                SELECT country.Code, country.Name, country.Continent, country.Region,
                       country.Population, city.Name AS CapitalName
                FROM country
                LEFT JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
                LIMIT ?
                """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<CountryPopulation> countries = new ArrayList<>();
                while (result.next()) {
                    countries.add(new CountryPopulation(
                            result.getString("Code").trim(),
                            result.getString("Name").trim(),
                            result.getString("Continent").trim(),
                            result.getString("Region").trim(),
                            result.getLong("Population"),
                            result.getString("CapitalName")));
                }
                return countries;
            }
        }
    }
    /**
     * Returns the most populated countries within a selected continent.
     *
     * @param continent continent name
     * @param limit maximum number of countries to return
     * @return countries in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findTopByContinent(
            String continent, int limit) throws SQLException {
        String selectedContinent = requireContinent(continent);

        if (limit <= 0) {
            throw new IllegalArgumentException("N must be a positive integer.");
        }

        String sql = """
            SELECT country.Code, country.Name, country.Continent, country.Region,
                   country.Population, city.Name AS CapitalName
            FROM country
            LEFT JOIN city ON city.ID = country.Capital
                           AND city.CountryCode = country.Code
            WHERE country.Continent = ?
            ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
            LIMIT ?
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, selectedContinent);
            statement.setInt(2, limit);

            try (ResultSet result = statement.executeQuery()) {
                List<CountryPopulation> countries = new ArrayList<>();

                while (result.next()) {
                    countries.add(new CountryPopulation(
                            result.getString("Code").trim(),
                            result.getString("Name").trim(),
                            result.getString("Continent").trim(),
                            result.getString("Region").trim(),
                            result.getLong("Population"),
                            result.getString("CapitalName")));
                }

                return countries;
            }
        }
    }

    /**
     * Returns all countries within a selected continent.
     *
     * @param continent continent name
     * @return countries in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findByContinent(String continent) throws SQLException {
        String sql = """
                SELECT country.Code, country.Name, country.Continent, country.Region,
                       country.Population, city.Name AS CapitalName
                FROM country
                LEFT JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                WHERE country.Continent = ?
                ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
                """;
        String selectedContinent = requireContinent(continent);
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, selectedContinent);
            try (ResultSet result = statement.executeQuery()) {
                List<CountryPopulation> countries = new ArrayList<>();
                while (result.next()) {
                    countries.add(new CountryPopulation(
                            result.getString("Code").trim(),
                            result.getString("Name").trim(),
                            result.getString("Continent").trim(),
                            result.getString("Region").trim(),
                            result.getLong("Population"),
                            result.getString("CapitalName")));
                }
                return countries;
            }
        }
    }

    /**
     * Returns all countries within a selected region.
     *
     * @param region region name
     * @return countries in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findByRegion(String region) throws SQLException {
        String sql = """
                SELECT country.Code, country.Name, country.Continent, country.Region,
                       country.Population, city.Name AS CapitalName
                FROM country
                LEFT JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                WHERE country.Region = ?
                ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
                """;
        String selectedRegion = requireRegion(region);
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, selectedRegion);
            try (ResultSet result = statement.executeQuery()) {
                List<CountryPopulation> countries = new ArrayList<>();
                while (result.next()) {
                    countries.add(new CountryPopulation(
                            result.getString("Code").trim(),
                            result.getString("Name").trim(),
                            result.getString("Continent").trim(),
                            result.getString("Region").trim(),
                            result.getLong("Population"),
                            result.getString("CapitalName")));
                }
                return countries;
            }
        }
    }

    /**
     * Returns the most populated countries within a selected region.
     *
     * @param region region name
     * @param limit maximum number of countries to return
     * @return countries in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CountryPopulation> findTopByRegion(String region, int limit) throws SQLException {
        if (limit <= 0) {
            throw new IllegalArgumentException("N must be a positive integer.");
        }
        String sql = """
                SELECT country.Code, country.Name, country.Continent, country.Region,
                       country.Population, city.Name AS CapitalName
                FROM country
                LEFT JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                WHERE country.Region = ?
                ORDER BY country.Population DESC, country.Name ASC, country.Code ASC
                LIMIT ?
                """;
        String selectedRegion = requireRegion(region);
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, selectedRegion);
            statement.setInt(2, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<CountryPopulation> countries = new ArrayList<>();
                while (result.next()) {
                    countries.add(new CountryPopulation(
                            result.getString("Code").trim(),
                            result.getString("Name").trim(),
                            result.getString("Continent").trim(),
                            result.getString("Region").trim(),
                            result.getLong("Population"),
                            result.getString("CapitalName")));
                }
                return countries;
            }
        }
    }

    private static String requireContinent(String continent) {
        if (continent == null || continent.isBlank()) {
            throw new IllegalArgumentException("Continent must not be blank.");
        }
        return continent.strip();
    }

    private static String requireRegion(String region) {
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("Region must not be blank.");
        }
        return region.strip();
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection open() throws SQLException;
    }
}
