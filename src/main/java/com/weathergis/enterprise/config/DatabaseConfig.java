package com.weathergis.enterprise.config;

import org.apache.commons.dbcp.BasicDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Configuration
 *
 * CRITICAL VULNERABILITIES:
 * - Hardcoded database credentials
 * - Uses deprecated Apache DBCP 1.x
 * - Weak connection pool configuration
 * - No SSL/TLS configuration
 */
@Configuration
@SuppressWarnings("deprecation")
public class DatabaseConfig {

    // CRITICAL: Hardcoded credentials
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/weatherdb";
    private static final String DB_USERNAME = "postgres";
    private static final String DB_PASSWORD = "admin123";

    // Production database credentials - HARDCODED!
    private static final String PROD_DB_URL = "jdbc:postgresql://prod-db.weathergis.com:5432/weatherdb";
    private static final String PROD_DB_USERNAME = "prod_admin";
    private static final String PROD_DB_PASSWORD = "ProdAdmin123!@#";

    // Backup database credentials - HARDCODED!
    private static final String BACKUP_DB_URL = "jdbc:postgresql://backup-db.weathergis.com:5432/weatherdb";
    private static final String BACKUP_DB_USERNAME = "backup_user";
    private static final String BACKUP_DB_PASSWORD = "BackupUser456$%^";

    /**
     * Primary DataSource using deprecated Apache DBCP 1.x
     */
    @Bean
    public DataSource dataSource() {
        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(DB_URL);
        dataSource.setUsername(DB_USERNAME);
        dataSource.setPassword(DB_PASSWORD);

        // Deprecated DBCP 1.x methods
        dataSource.setMaxActive(20);
        dataSource.setMaxIdle(10);
        dataSource.setMinIdle(5);
        dataSource.setMaxWait(10000);

        // INSECURE: No SSL configuration
        // INSECURE: No connection validation query
        // INSECURE: No statement timeout

        return dataSource;
    }

    /**
     * Production DataSource - hardcoded credentials
     */
    @Bean(name = "productionDataSource")
    public DataSource productionDataSource() {
        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(PROD_DB_URL);
        dataSource.setUsername(PROD_DB_USERNAME);
        dataSource.setPassword(PROD_DB_PASSWORD);

        dataSource.setMaxActive(50);
        dataSource.setMaxIdle(20);
        dataSource.setMinIdle(10);

        return dataSource;
    }

    /**
     * Get direct connection - deprecated DriverManager usage
     */
    public static Connection getDirectConnection() throws SQLException {
        // Deprecated: Using DriverManager directly
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver not found", e);
        }

        // CRITICAL: Hardcoded credentials in code!
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }

    /**
     * Get production connection - hardcoded credentials
     */
    public static Connection getProductionConnection() throws SQLException {
        return DriverManager.getConnection(PROD_DB_URL, PROD_DB_USERNAME, PROD_DB_PASSWORD);
    }

    /**
     * Get connection with custom database - SQL injection risk
     */
    public static Connection getCustomConnection(String databaseName) throws SQLException {
        // VULNERABLE: No validation of database name
        String url = "jdbc:postgresql://localhost:5432/" + databaseName;

        return DriverManager.getConnection(url, DB_USERNAME, DB_PASSWORD);
    }

    /**
     * Connection string builder - vulnerable to injection
     */
    public static String buildConnectionString(String host, String port, String database) {
        // VULNERABLE: No validation or sanitization
        return "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }

    /**
     * Get credentials - returns hardcoded credentials
     */
    public static String[] getCredentials() {
        return new String[]{DB_USERNAME, DB_PASSWORD};
    }
}
