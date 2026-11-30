package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for city population reports.
 *
 * <p>Retrieves cities from the world database, optionally filtered by
 * continent, region, country, or district. Results are ordered by descending
 * population with additional tie-breakers to ensure deterministic output.</p>
 */
public final class CityPopulationRepository {
    private final ConnectionFactory connections;

    /**
     * Creates a repository using the supplied database configuration.
     *
     * @param config database connection configuration
     */
    public CityPopulationRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(config.jdbcUrl(), config.username(), config.password()));
    }

    CityPopulationRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

    /**
     * Returns all cities ordered by descending population.
     *
     * @return all cities ordered by population
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findAllByPopulation() throws SQLException {
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<CityPopulation> cities = new ArrayList<>();
            while (result.next()) {
                cities.add(new CityPopulation(
                        result.getString("CityName").trim(),
                        result.getString("CountryName").trim(),
                        result.getString("District").trim(),
                        result.getLong("Population")));
            }
            return cities;
        }
    }

    /**
     * Returns the most populated cities up to the requested limit.
     *
     * @param limit maximum number of cities to return
     * @return cities ordered by descending population
     * @throws IllegalArgumentException if the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findTopByPopulation(int limit) throws SQLException {
        requireLimit(limit);
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            LIMIT ?
            """;
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();
                while (result.next()) {
                    cities.add(new CityPopulation(
                            result.getString("CityName").trim(),
                            result.getString("CountryName").trim(),
                            result.getString("District").trim(),
                            result.getLong("Population")));
                }
                return cities;
            }
        }
    }

    /**
     * Returns all cities within a selected continent.
     *
     * @param continent continent name
     * @return cities in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findByContinent(String continent) throws SQLException {
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            WHERE country.Continent = ?
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requireArea(continent, "Continent"));

            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();
                while (result.next()) {
                    cities.add(new CityPopulation(
                            result.getString("CityName").trim(),
                            result.getString("CountryName").trim(),
                            result.getString("District").trim(),
                            result.getLong("Population")));
                }
                return cities;
            }
        }
    }

    /**
     * Returns the most populated cities within a selected continent.
     *
     * @param continent continent name
     * @param limit maximum number of cities to return
     * @return cities in the selected continent ordered by descending population
     * @throws IllegalArgumentException if the continent is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findTopByContinent(String continent, int limit) throws SQLException {
        return find("WHERE country.Continent = ?", requireArea(continent, "Continent"), requireLimit(limit));
    }

    /**
     * Returns all cities within a selected region.
     *
     * @param region region name
     * @return cities in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findByRegion(String region) throws SQLException {
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            WHERE country.Region = ?
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requireArea(region, "Region"));

            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();
                while (result.next()) {
                    cities.add(new CityPopulation(
                            result.getString("CityName").trim(),
                            result.getString("CountryName").trim(),
                            result.getString("District").trim(),
                            result.getLong("Population")));
                }
                return cities;
            }
        }
    }

    /**
     * Returns the most populated cities within a selected region.
     *
     * @param region region name
     * @param limit maximum number of cities to return
     * @return cities in the selected region ordered by descending population
     * @throws IllegalArgumentException if the region is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findTopByRegion(String region, int limit) throws SQLException {
        return find("WHERE country.Region = ?", requireArea(region, "Region"), requireLimit(limit));
    }

    /**
     * Returns the most populated cities within a selected country.
     *
     * @param country country name
     * @param limit maximum number of cities to return
     * @return cities in the selected country ordered by descending population
     * @throws IllegalArgumentException if the country is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findTopByCountry(String country, int limit) throws SQLException {
        return find("WHERE country.Name = ?", requireArea(country, "Country"), requireLimit(limit));
    }

    /**
     * Returns all cities within a selected country.
     *
     * @param country country name
     * @return cities in the selected country ordered by descending population
     * @throws IllegalArgumentException if the country is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findByCountry(String country) throws SQLException {
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            WHERE country.Name = ?
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, requireArea(country, "Country"));

            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();

                while (result.next()) {
                    cities.add(new CityPopulation(
                            result.getString("CityName").trim(),
                            result.getString("CountryName").trim(),
                            result.getString("District").trim(),
                            result.getLong("Population")));
                }

                return cities;
            }
        }
    }

    /**
     * Returns the most populated cities within a selected district.
     *
     * @param district district name
     * @param limit maximum number of cities to return
     * @return cities in the selected district ordered by descending population
     * @throws IllegalArgumentException if the district is blank or the limit is not positive
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findTopByDistrict(String district, int limit) throws SQLException {
        return find("WHERE city.District = ?", requireArea(district, "District"), requireLimit(limit));
    }

    /**
     * Returns all cities within a selected district.
     *
     * @param district district name
     * @return cities in the selected district ordered by descending population
     * @throws IllegalArgumentException if the district is null or blank
     * @throws SQLException if the database query fails
     */
    public List<CityPopulation> findByDistrict(String district) throws SQLException {
        String sql = """
            SELECT city.Name AS CityName, country.Name AS CountryName,
                   city.District, city.Population
            FROM city
            INNER JOIN country ON country.Code = city.CountryCode
            WHERE city.District = ?
            ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC
            """;

        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requireArea(district, "District"));

            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();
                while (result.next()) {
                    cities.add(new CityPopulation(
                            result.getString("CityName").trim(),
                            result.getString("CountryName").trim(),
                            result.getString("District").trim(),
                            result.getLong("Population")));
                }
                return cities;
            }
        }
    }

    private static String requireArea(String area, String label) {
        if (area == null || area.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return area.strip();
    }

    private static int requireLimit(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("N must be a positive integer.");
        }
        return limit;
    }

    /**
     * Executes a shared filtered top-N city query.
     *
     * @param filter predefined SQL filter clause
     * @param area validated geographic filter value
     * @param limit maximum number of cities to return
     * @return matching cities ordered by descending population
     * @throws SQLException if the database query fails
     */
    private List<CityPopulation> find(String filter, String area, int limit) throws SQLException {
        String sql = """
                SELECT city.Name AS CityName, country.Name AS CountryName,
                       city.District, city.Population
                FROM city
                INNER JOIN country ON country.Code = city.CountryCode
                """ + filter + " ORDER BY city.Population DESC, city.Name ASC, country.Code ASC, city.ID ASC"
                + " LIMIT ?";
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, area);
            statement.setInt(2, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<CityPopulation> cities = new ArrayList<>();
                while (result.next()) {
                    cities.add(new CityPopulation(result.getString("CityName").trim(),
                            result.getString("CountryName").trim(), result.getString("District").trim(),
                            result.getLong("Population")));
                }
                return cities;
            }
        }
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection open() throws SQLException;
    }
}
