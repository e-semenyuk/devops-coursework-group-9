package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for capital-city population reports.
 *
 * <p>Retrieves capital cities from the world database, optionally filtered
 * by continent or region, and orders results by descending population.</p>
 */
public final class CapitalCityRepository {
    private final ConnectionFactory connections;

    /**
     * Creates a repository using the supplied database configuration.
     *
     * @param config database connection configuration
     */
    public CapitalCityRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(
                config.jdbcUrl(), config.username(), config.password()));
    }

    CapitalCityRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    /**
     * Returns all capital cities ordered by descending population.
     *
     * @return all capital cities ordered by population
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findAll() throws SQLException {
        return find("", null, null);
    }

    /**
     * Returns all capital cities within a selected continent.
     *
     * @param continent continent name
     * @return capital cities in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findByContinent(String continent) throws SQLException {
        return find("WHERE country.Continent = ?", requireArea(continent, "Continent"), null);
    }

    /**
     * Returns all capital cities within a selected region.
     *
     * @param region region name
     * @return capital cities in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findByRegion(String region) throws SQLException {
        return find("WHERE country.Region = ?", requireArea(region, "Region"), null);
    }

    /**
     * Returns the most populated capital cities up to the requested limit.
     *
     * @param limit maximum number of capital cities to return
     * @return capital cities ordered by descending population
     * @throws IllegalArgumentException if the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findTop(int limit) throws SQLException {
        return find("", null, requireLimit(limit));
    }

    /**
     * Returns the most populated capital cities within a selected continent.
     *
     * @param continent continent name
     * @param limit maximum number of capital cities to return
     * @return capital cities in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findTopByContinent(String continent, int limit) throws SQLException {
        return find("WHERE country.Continent = ?", requireArea(continent, "Continent"), requireLimit(limit));
    }

    /**
     * Returns the most populated capital cities within a selected region.
     *
     * @param region region name
     * @param limit maximum number of capital cities to return
     * @return capital cities in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CapitalCity> findTopByRegion(String region, int limit) throws SQLException {
        return find("WHERE country.Region = ?", requireArea(region, "Region"), requireLimit(limit));
    }

    private static int requireLimit(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("N must be a positive integer.");
        }
        return limit;
    }

    private static String requireArea(String area, String label) {
        if (area == null || area.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return area.strip();
    }

    /**
     * Executes the shared capital-city query with an optional geographic filter
     * and optional result limit.
     *
     * @param filter predefined SQL filter clause
     * @param area validated geographic filter value, or null when no filter is required
     * @param limit maximum number of results, or null when no limit is required
     * @return matching capital cities ordered by descending population
     * @throws SQLException if the database query fails
     */
    private List<CapitalCity> find(String filter, String area, Integer limit) throws SQLException {
        String sql = """
                SELECT city.Name AS CapitalName, country.Name AS CountryName,
                       city.Population
                FROM country
                INNER JOIN city ON city.ID = country.Capital
                               AND city.CountryCode = country.Code
                """ + filter + " ORDER BY city.Population DESC, city.Name ASC, country.Code ASC"
                + (limit == null ? "" : " LIMIT ?");
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int parameter = 1;
            if (area != null) {
                statement.setString(parameter++, area);
            }
            if (limit != null) {
                statement.setInt(parameter, limit);
            }
            try (ResultSet result = statement.executeQuery()) {
                List<CapitalCity> capitals = new ArrayList<>();
                while (result.next()) {
                    capitals.add(new CapitalCity(result.getString("CapitalName").trim(),
                            result.getString("CountryName").trim(), result.getLong("Population")));
                }
                return capitals;
            }
        }
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection open() throws SQLException;
    }
}
