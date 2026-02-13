package com.weathergis.enterprise.dao;

import com.weathergis.enterprise.model.entity.WeatherStation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Weather Station DAO
 *
 * VULNERABILITIES:
 * - SQL injection via string concatenation
 * - N+1 query problem
 * - Deprecated Date usage
 */
@Repository
@SuppressWarnings("deprecation")
public class WeatherStationDAO {

    private final JdbcTemplate jdbcTemplate;

    public WeatherStationDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * SQL INJECTION: String concatenation
     */
    public List<WeatherStation> findByCode(String code) {
        String sql = "SELECT * FROM weather_station WHERE station_code = '" + code + "'";
        return jdbcTemplate.query(sql, new WeatherStationRowMapper());
    }

    /**
     * SQL INJECTION: Dynamic WHERE clause
     */
    public List<WeatherStation> search(String nameFilter, String activeFilter) {
        StringBuilder sql = new StringBuilder("SELECT * FROM weather_station WHERE 1=1");

        if (nameFilter != null) {
            sql.append(" AND name LIKE '%").append(nameFilter).append("%'");
        }

        if (activeFilter != null) {
            sql.append(" AND active = ").append(activeFilter);
        }

        return jdbcTemplate.query(sql.toString(), new WeatherStationRowMapper());
    }

    /**
     * N+1 Query Problem
     */
    public List<WeatherStation> findAllWithObservations() {
        List<WeatherStation> stations = jdbcTemplate.query(
                "SELECT * FROM weather_station",
                new WeatherStationRowMapper()
        );

        // N+1: Loads observations for each station separately
        for (WeatherStation station : stations) {
            String sql = "SELECT COUNT(*) FROM weather_observation WHERE station_id = " + station.getId();
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            // Sets count but doesn't load actual observations
        }

        return stations;
    }

    private static class WeatherStationRowMapper implements RowMapper<WeatherStation> {
        @Override
        public WeatherStation mapRow(ResultSet rs, int rowNum) throws SQLException {
            WeatherStation station = new WeatherStation();
            station.setId(rs.getLong("id"));
            station.setStationCode(rs.getString("station_code"));
            station.setName(rs.getString("name"));
            station.setLocation(rs.getString("location"));
            station.setElevation(rs.getDouble("elevation"));
            station.setActive(rs.getBoolean("active"));
            station.setInstalledDate(new Date(rs.getDate("installed_date").getTime()));
            return station;
        }
    }
}
