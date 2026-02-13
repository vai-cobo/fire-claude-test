package com.weathergis.enterprise.util;

import org.apache.commons.dbcp.BasicDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connection Manager - Singleton pattern
 *
 * VULNERABILITIES:
 * - Thread-unsafe singleton (race condition in getInstance)
 * - Uses deprecated DriverManager API
 * - Uses deprecated Apache DBCP 1.x
 * - Hardcoded database credentials
 * - No proper connection pool management
 */
@SuppressWarnings("deprecation")
public class ConnectionManager {

    private static ConnectionManager instance;
    private BasicDataSource dataSource;

    // Hardcoded credentials - SECURITY VULNERABILITY
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/weatherdb";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "admin123";

    /**
     * Private constructor - but not thread-safe!
     */
    private ConnectionManager() {
        initDataSource();
    }

    /**
     * CRITICAL: Thread-unsafe singleton - RACE CONDITION!
     * Multiple threads can create multiple instances
     */
    public static ConnectionManager getInstance() {
        if (instance == null) {
            // Race condition here! Multiple threads can pass this check
            instance = new ConnectionManager();
        }
        return instance;
    }

    /**
     * Initialize deprecated Apache DBCP 1.x connection pool
     */
    private void initDataSource() {
        // Using old Apache DBCP 1.2.2 (deprecated, use DBCP 2.x or HikariCP)
        dataSource = new BasicDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(DB_URL);
        dataSource.setUsername(DB_USER);
        dataSource.setPassword(DB_PASSWORD);

        // Poor configuration
        dataSource.setInitialSize(5);
        dataSource.setMaxActive(10);  // Deprecated method in DBCP 1.x
        dataSource.setMaxIdle(5);
        dataSource.setMaxWait(10000);

        // No validation query or connection testing
    }

    /**
     * Get connection from pool
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            initDataSource();
        }
        return dataSource.getConnection();
    }

    /**
     * DEPRECATED: Direct DriverManager usage (bypasses pooling)
     */
    public Connection getDirectConnection() throws SQLException {
        // Deprecated: Using DriverManager directly instead of DataSource
        try {
            // Deprecated: Explicit driver loading (not needed since JDBC 4.0)
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL driver not found", e);
        }

        // Hardcoded credentials again!
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Get connection with custom credentials - SQL injection risk
     */
    public Connection getConnection(String username, String password) throws SQLException {
        // No validation of credentials - potential injection point
        return DriverManager.getConnection(DB_URL, username, password);
    }

    /**
     * Finalize method - deprecated in Java 9+
     */
    @Override
    protected void finalize() throws Throwable {
        try {
            if (dataSource != null) {
                dataSource.close();
            }
        } finally {
            super.finalize();
        }
    }
}
