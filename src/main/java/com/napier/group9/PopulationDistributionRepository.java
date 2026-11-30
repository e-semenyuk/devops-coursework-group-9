package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for population-distribution reports.
 *
 * <p>Calculates total population and the population living in cities
 * for continent, region, and country groupings. Country populations are
 * counted once, while city populations are aggregated separately.</p>
 */
public final class PopulationDistributionRepository {
    private final ConnectionFactory connections;
    /**
     * Creates a repository using the supplied database configuration.
     *
     * @param config database connection configuration
     */
    public PopulationDistributionRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(config.jdbcUrl(), config.username(), config.password()));
    }

    PopulationDistributionRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    /**
     * Returns population distribution grouped by continent.
     *
     * @return continent population distribution records
     * @throws SQLException if the database query fails
     */
    public List<PopulationDistribution> findByContinent() throws SQLException {
        return find("country.Continent", "country.Continent");
    }

    /**
     * Returns population distribution grouped by region.
     *
     * @return region population distribution records
     * @throws SQLException if the database query fails
     */
    public List<PopulationDistribution> findByRegion() throws SQLException {
        return find("country.Region", "country.Region");
    }

    /**
     * Returns population distribution grouped by country.
     *
     * @return country population distribution records
     * @throws SQLException if the database query fails
     */
    public List<PopulationDistribution> findByCountry() throws SQLException {
        return find("country.Name", "country.Name, country.Code");
    }

    /**
     * Executes the shared population-distribution query for a predefined grouping.
     *
     * <p>The supplied column expressions are internal constants selected by the
     * report methods and are never taken from user input.</p>
     *
     * @param nameColumn SQL expression used as the displayed area name
     * @param groupColumns SQL columns used for grouping the results
     * @return population distribution records for the selected grouping
     * @throws SQLException if the database query fails
     */
    // Column names come from report methods, not user input.
    private List<PopulationDistribution> find(String nameColumn, String groupColumns) throws SQLException {
        String sql = "SELECT " + nameColumn + """
                 AS AreaName, SUM(country.Population) AS TotalPopulation,
                       SUM(COALESCE(city_totals.Population, 0)) AS CityPopulation
                FROM country
                LEFT JOIN (
                    SELECT CountryCode, SUM(Population) AS Population
                    FROM city GROUP BY CountryCode
                ) city_totals ON city_totals.CountryCode = country.Code
                GROUP BY
                """ + groupColumns + " ORDER BY CAST(" + nameColumn + " AS CHAR(52)), " + groupColumns;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<PopulationDistribution> groups = new ArrayList<>();
            while (result.next()) {
                groups.add(new PopulationDistribution(result.getString("AreaName").trim(),
                        result.getLong("TotalPopulation"), result.getLong("CityPopulation")));
            }
            return groups;
        }
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection open() throws SQLException;
    }
}
