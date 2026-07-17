package com.thushan.studentmanagement.util;

import com.thushan.studentmanagement.exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {

    private static final Logger LOGGER = LoggerFactory.getLogger(DBConnection.class);
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DBConnection.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new DatabaseException("database.properties file not found on classpath");
            }
            PROPERTIES.load(input);
            Class.forName(PROPERTIES.getProperty("db.driver"));
            LOGGER.info("Oracle JDBC driver loaded successfully");
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.error("Failed to initialize database configuration", e);
            throw new DatabaseException("Failed to initialize database configuration", e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    PROPERTIES.getProperty("db.url"),
                    PROPERTIES.getProperty("db.username"),
                    PROPERTIES.getProperty("db.password"));
        } catch (SQLException e) {
            LOGGER.error("Unable to obtain database connection", e);
            throw new DatabaseException("データベースに接続できません。しばらくしてから再度お試しください。", e);
        }
    }
}
