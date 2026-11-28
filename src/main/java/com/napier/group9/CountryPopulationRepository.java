package com.napier.group9;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class CountryPopulationRepository {
    private final ConnectionFactory connections;

    public CountryPopulationRepository(DatabaseConfig config) {
        this(() -> DriverManager.getConnection(config.jdbcUrl(), config.username(), config.password()));
    }

    CountryPopulationRepository(ConnectionFactory connections) {
        this.connections = connections;
    }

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
