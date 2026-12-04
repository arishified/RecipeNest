package com.recipenest.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static volatile HikariDataSource dataSource;

    private static HikariDataSource getDataSource() throws SQLException {
        if (dataSource == null) {
            synchronized (DatabaseConnection.class) {
                if (dataSource == null) {
                    dataSource = createDataSource();
                }
            }
        }
        return dataSource;
    }

    private static HikariDataSource createDataSource() throws SQLException {
        String host = System.getenv("MYSQLHOST");
        String url;
        String username;
        String password;

        if (host != null && !host.isBlank()) {
            String port = System.getenv("MYSQLPORT");
            String database = System.getenv("MYSQLDATABASE");
            username = System.getenv("MYSQLUSER");
            password = System.getenv("MYSQLPASSWORD");

            if (port == null || database == null || username == null || password == null) {
                throw new SQLException("Cloud database environment variables are incomplete.");
            }
            url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?sslMode=REQUIRED";
        } else {
            url = "jdbc:mysql://localhost:3306/project_db";
            username = "root";
            password = System.getenv("RECIPENEST_DB_PASSWORD");
        }

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Database credentials are missing.");
        }

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(15000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(1200000);
        config.setPoolName("RecipeNestHikariPool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        logger.info("Initializing HikariCP connection pool for {}", url.split("\\?")[0]);
        return new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Shutting down RecipeNestHikariPool");
            dataSource.close();
        }
    }
}