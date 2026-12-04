package com.ap.helpdesk.server;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Checks the configured MySQL connection without starting the helpdesk server. */
public final class DatabaseConnectionCheck {

    public static void main(String[] args) {
        try {
            checkConnection();
        } catch (IOException | SQLException | IllegalArgumentException exception) {
            System.err.println("Database check failed: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void checkConnection() throws IOException, SQLException {
        Properties settings = new Properties();
        try (InputStream config = DatabaseConnectionCheck.class
                .getResourceAsStream("/application.properties")) {
            if (config == null) {
                throw new IOException("application.properties was not found on the classpath.");
            }
            settings.load(config);
        }

        String url = settings.getProperty("spring.datasource.url", "").trim();
        String username = settings.getProperty("spring.datasource.username", "").trim();
        String password = settings.getProperty("spring.datasource.password", "");
        if (url.isEmpty() || username.isEmpty()) {
            throw new IllegalArgumentException(
                    "Set spring.datasource.url and spring.datasource.username in application.properties.");
        }

        DriverManager.setLoginTimeout(5);
        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(5);
            try (ResultSet result = statement.executeQuery("SELECT DATABASE()")) {
                if (!result.next() || result.getString(1) == null) {
                    throw new SQLException("The connection opened, but no database is selected.");
                }
                System.out.println("Connected successfully to MySQL database: " + result.getString(1));
            }
        }
    }
}