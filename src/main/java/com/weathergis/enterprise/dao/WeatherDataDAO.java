package com.weathergis.enterprise.dao;

import com.weathergis.enterprise.model.entity.WeatherObservation;
import com.weathergis.enterprise.util.ConnectionManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object for weather data
 *
 * VULNERABILITIES:
 * - Multiple SQL injection vulnerabilities via string concatenation
 * - Uses deprecated Statement instead of PreparedStatement
 * - Uses deprecated JDBC patterns (DriverManager, manual connection handling)
 * - Resource leaks (connections not properly closed)
 * - Uses deprecated Date instead of LocalDateTime
 */
@Repository
@SuppressWarnings("deprecation")
public class WeatherDataDAO {

    private final JdbcTemplate jdbcTemplate;

    public WeatherDataDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * CRITICAL SQL INJECTION: String concatenation in WHERE clause
     */
    public List<WeatherObservation> findByStationId(String stationId) {
        // VULNERABLE: Direct string concatenation
        String sql = "SELECT * FROM weather_observation WHERE station_id = '" + stationId + "'";

        return jdbcTemplate.query(sql, new WeatherObservationRowMapper());
    }

    /**
     * CRITICAL SQL INJECTION: Dynamic query building
     */
    public List<WeatherObservation> searchByLocation(String location, String startDate, String endDate) {
        // VULNERABLE: Building SQL with user input
        StringBuilder sql = new StringBuilder("SELECT * FROM weather_observation WHERE 1=1");

        if (location != null) {
            sql.append(" AND location LIKE '%").append(location).append("%'");
        }

        if (startDate != null) {
            sql.append(" AND observation_time >= '").append(startDate).append("'");
        }

        if (endDate != null) {
            sql.append(" AND observation_time <= '").append(endDate).append("'");
        }

        return jdbcTemplate.query(sql.toString(), new WeatherObservationRowMapper());
    }

    /**
     * CRITICAL SQL INJECTION: Uses deprecated Statement API directly
     */
    public List<WeatherObservation> findByCoordinates(String lat, String lon) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // Deprecated: Using DriverManager directly instead of connection pool
            conn = ConnectionManager.getInstance().getConnection();

            // Deprecated: Using Statement instead of PreparedStatement
            stmt = conn.createStatement();

            // VULNERABLE: SQL injection via string concatenation
            String sql = "SELECT * FROM weather_observation WHERE " +
                    "ST_Distance(location, ST_MakePoint(" + lon + ", " + lat + ")) < 1000";

            rs = stmt.executeQuery(sql);

            List<WeatherObservation> results = new ArrayList<>();
            while (rs.next()) {
                results.add(mapResultSet(rs));
            }

            return results;

        } catch (SQLException e) {
            throw new RuntimeException("Database error", e);
        } finally {
            // RESOURCE LEAK: Not properly closing in all cases
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                // Connection NOT closed - LEAK!
            } catch (SQLException e) {
                // Swallowing exception - bad practice
            }
        }
    }

    /**
     * CRITICAL: Execute arbitrary SQL - EXTREMELY DANGEROUS
     */
    public List<Object> executeRawQuery(String query) {
        List<Object> results = new ArrayList<>();

        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            Statement stmt = conn.createStatement();

            // CRITICAL VULNERABILITY: Execute any SQL from user
            ResultSet rs = stmt.executeQuery(query);

            ResultSetMetaData metadata = rs.getMetaData();
            int columnCount = metadata.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                results.add(row);
            }

            // Resources not closed - LEAK!

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return results;
    }

    /**
     * Deprecated RowMapper using old Date API
     */
    private static class WeatherObservationRowMapper implements RowMapper<WeatherObservation> {
        @Override
        public WeatherObservation mapRow(ResultSet rs, int rowNum) throws SQLException {
            WeatherObservation obs = new WeatherObservation();
            obs.setId(rs.getLong("id"));
            obs.setStationId(rs.getInt("station_id"));

            // Deprecated: Using java.util.Date instead of LocalDateTime
            Timestamp timestamp = rs.getTimestamp("observation_time");
            obs.setObservationTime(new Date(timestamp.getTime()));

            obs.setTemperature(rs.getDouble("temperature"));
            obs.setPrecipitation(rs.getDouble("precipitation"));
            obs.setWindSpeed(rs.getDouble("wind_speed"));

            return obs;
        }
    }

    /**
     * Helper method with deprecated Date handling
     */
    private WeatherObservation mapResultSet(ResultSet rs) throws SQLException {
        WeatherObservation obs = new WeatherObservation();
        obs.setId(rs.getLong("id"));
        obs.setStationId(rs.getInt("station_id"));

        // Deprecated Date API usage
        obs.setObservationTime(new Date(rs.getTimestamp("observation_time").getTime()));
        obs.setTemperature(rs.getDouble("temperature"));
        obs.setPrecipitation(rs.getDouble("precipitation"));

        return obs;
    }

    /**
     * Batch insert with SQL injection vulnerability
     */
    public void batchInsert(List<String> stationIds, List<String> values) {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/weatherdb",
                    "postgres",
                    "password123"  // HARDCODED PASSWORD!
            );

            stmt = conn.createStatement();

            for (int i = 0; i < stationIds.size(); i++) {
                // VULNERABLE: SQL injection in batch operations
                String sql = "INSERT INTO weather_observation (station_id, data) VALUES ('" +
                        stationIds.get(i) + "', '" + values.get(i) + "')";
                stmt.addBatch(sql);
            }

            stmt.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            // Improper resource cleanup
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException ignored) {
            }
            // Connection not closed!
        }
    }
}
