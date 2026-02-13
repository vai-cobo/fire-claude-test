package com.weathergis.enterprise.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Spatial Analysis Service
 *
 * ISSUES:
 * - Poor query optimization
 * - No spatial indexes mentioned
 * - Inefficient queries
 */
@Service
@SuppressWarnings("deprecation")
public class SpatialAnalysisService {

    private final JdbcTemplate jdbcTemplate;

    public SpatialAnalysisService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Find nearby stations - inefficient without spatial index
     */
    public List<Map<String, Object>> findNearbyStations(double lat, double lon, double distanceKm) {
        // INEFFICIENT: Full table scan without spatial index
        String sql = "SELECT * FROM weather_station WHERE " +
                "ST_Distance(location, ST_MakePoint(" + lon + ", " + lat + ")) < " + distanceKm;

        return jdbcTemplate.queryForList(sql);
    }
}
