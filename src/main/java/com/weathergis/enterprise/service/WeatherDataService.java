package com.weathergis.enterprise.service;

import com.weathergis.enterprise.cache.WeatherDataCache;
import com.weathergis.enterprise.dao.WeatherDataDAO;
import com.weathergis.enterprise.model.dto.WeatherDataDTO;
import com.weathergis.enterprise.model.entity.WeatherObservation;
import com.weathergis.enterprise.util.ConnectionManager;
import com.weathergis.enterprise.util.CryptoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * GOD CLASS: WeatherDataService
 *
 * ANTI-PATTERNS:
 * - God class (does everything: parsing, processing, storage, rendering, crypto)
 * - 500+ lines of code
 * - Multiple responsibilities (SRP violation)
 * - Mutable static state
 * - Deprecated Date/Calendar/SimpleDateFormat usage
 * - Thread-unsafe SimpleDateFormat
 * - SQL injection vulnerabilities
 * - Resource leaks
 * - No error handling
 * - Tight coupling
 */
@Service
@SuppressWarnings("deprecation")
public class WeatherDataService {

    @Autowired
    private WeatherDataDAO weatherDataDAO;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Thread-unsafe! SimpleDateFormat is not thread-safe
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // Deprecated: Using old Date/Calendar APIs
    private static final Calendar calendar = Calendar.getInstance();

    // Static mutable state - thread-unsafe
    private static int requestCount = 0;
    private static Date lastRequestTime = new Date();

    // Hardcoded configuration
    private static final int MAX_RESULTS = 10000;
    private static final String DEFAULT_STATION = "STATION_001";

    /**
     * Get weather data by station - SQL INJECTION
     */
    public List<WeatherDataDTO> getWeatherDataByStation(String stationId) {
        requestCount++;
        lastRequestTime = new Date();

        // Check cache first
        String cacheKey = "station_" + stationId;
        WeatherDataDTO cached = WeatherDataCache.get(cacheKey);
        if (cached != null) {
            return Collections.singletonList(cached);
        }

        // SQL INJECTION: Passes unsanitized input to DAO
        List<WeatherObservation> observations = weatherDataDAO.findByStationId(stationId);

        List<WeatherDataDTO> dtos = new ArrayList<>();
        for (WeatherObservation obs : observations) {
            dtos.add(convertToDTO(obs));
        }

        // Cache results (memory leak)
        if (!dtos.isEmpty()) {
            WeatherDataCache.put(cacheKey, dtos.get(0));
        }

        return dtos;
    }

    /**
     * Search weather data - SQL INJECTION
     */
    public List<WeatherDataDTO> searchWeatherData(String location, String startDate, String endDate) {
        // SQL INJECTION: Passes unsanitized input
        List<WeatherObservation> observations = weatherDataDAO.searchByLocation(location, startDate, endDate);

        List<WeatherDataDTO> results = new ArrayList<>();
        for (WeatherObservation obs : observations) {
            results.add(convertToDTO(obs));
        }

        return results;
    }

    /**
     * Get weather at coordinates - SQL INJECTION
     */
    public WeatherDataDTO getWeatherAtCoordinates(String lat, String lon, Date timestamp) {
        // Deprecated: Using Date instead of LocalDateTime
        calendar.setTime(timestamp);

        // SQL INJECTION: Coordinates passed unsanitized
        List<WeatherObservation> observations = weatherDataDAO.findByCoordinates(lat, lon);

        if (!observations.isEmpty()) {
            return convertToDTO(observations.get(0));
        }

        return null;
    }

    /**
     * Execute raw SQL - CRITICAL SQL INJECTION
     */
    public List<Object> executeRawQuery(String query) {
        // CRITICAL: Execute arbitrary SQL!
        return weatherDataDAO.executeRawQuery(query);
    }

    /**
     * Export all data - MEMORY ISSUE (loads everything to memory)
     */
    public byte[] exportAllData(String format, String filter) {
        // Build SQL with injection vulnerability
        String sql = "SELECT * FROM weather_observation";
        if (filter != null && !filter.isEmpty()) {
            sql += " WHERE " + filter; // SQL INJECTION!
        }

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);

        // Convert to format
        StringBuilder output = new StringBuilder();

        if ("csv".equalsIgnoreCase(format)) {
            for (Map<String, Object> row : results) {
                for (Object value : row.values()) {
                    output.append(value).append(",");
                }
                output.append("\n");
            }
        } else if ("json".equalsIgnoreCase(format)) {
            // Poor JSON generation (should use Jackson)
            output.append("[");
            for (int i = 0; i < results.size(); i++) {
                output.append("{");
                Map<String, Object> row = results.get(i);
                int j = 0;
                for (Map.Entry<String, Object> entry : row.entrySet()) {
                    output.append("\"").append(entry.getKey()).append("\":\"")
                            .append(entry.getValue()).append("\"");
                    if (j < row.size() - 1) output.append(",");
                    j++;
                }
                output.append("}");
                if (i < results.size() - 1) output.append(",");
            }
            output.append("]");
        }

        // Convert entire output to bytes (memory intensive)
        return output.toString().getBytes();
    }

    /**
     * Convert entity to DTO - lots of deprecated Date manipulation
     */
    private WeatherDataDTO convertToDTO(WeatherObservation obs) {
        WeatherDataDTO dto = new WeatherDataDTO();

        dto.setStationId(String.valueOf(obs.getStationId()));
        dto.setTemperature(obs.getTemperature());
        dto.setPrecipitation(obs.getPrecipitation());

        // Deprecated: Using SimpleDateFormat (not thread-safe!)
        synchronized (dateFormat) {
            dto.setTimestamp(dateFormat.format(obs.getObservationTime()));
        }

        return dto;
    }

    /**
     * Bulk data processing - inefficient O(n²) algorithm
     */
    public void processBulkData(List<String> stationIds, List<String> values) {
        for (int i = 0; i < stationIds.size(); i++) {
            for (int j = 0; j < values.size(); j++) {
                // O(n²) - inefficient nested loops
                if (i == j) {
                    String encrypted = encryptData(values.get(j));
                    storeData(stationIds.get(i), encrypted);
                }
            }
        }
    }

    /**
     * Encrypt data - uses weak crypto
     */
    private String encryptData(String data) {
        try {
            // Uses weak DES encryption
            return CryptoUtils.encryptDES(data);
        } catch (Exception e) {
            // Swallows exception
            return data;
        }
    }

    /**
     * Store data - SQL injection via batch insert
     */
    private void storeData(String stationId, String data) {
        weatherDataDAO.batchInsert(
                Collections.singletonList(stationId),
                Collections.singletonList(data)
        );
    }

    /**
     * Calculate statistics - deprecated Calendar usage
     */
    public Map<String, Object> calculateStatistics(String stationId, String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();

        // Deprecated: Calendar manipulation
        Calendar start = Calendar.getInstance();
        Calendar end = Calendar.getInstance();

        try {
            start.setTime(dateFormat.parse(startDate));
            end.setTime(dateFormat.parse(endDate));
        } catch (Exception e) {
            // Swallows exception
            return stats;
        }

        // SQL injection
        List<WeatherDataDTO> data = searchWeatherData(stationId, startDate, endDate);

        double totalTemp = 0;
        double maxTemp = Double.MIN_VALUE;
        double minTemp = Double.MAX_VALUE;

        for (WeatherDataDTO dto : data) {
            double temp = dto.getTemperature();
            totalTemp += temp;
            if (temp > maxTemp) maxTemp = temp;
            if (temp < minTemp) minTemp = temp;
        }

        stats.put("count", data.size());
        stats.put("avgTemp", data.size() > 0 ? totalTemp / data.size() : 0);
        stats.put("maxTemp", maxTemp);
        stats.put("minTemp", minTemp);
        stats.put("startDate", start.getTime()); // Returns deprecated Date
        stats.put("endDate", end.getTime());

        return stats;
    }

    /**
     * Data aggregation - loads everything to memory
     */
    public List<Map<String, Object>> aggregateByMonth(String year) {
        // SQL injection
        String sql = "SELECT * FROM weather_observation WHERE EXTRACT(YEAR FROM observation_time) = " + year;

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);

        // Group by month - inefficient algorithm
        Map<Integer, List<Map<String, Object>>> byMonth = new HashMap<>();

        for (Map<String, Object> row : results) {
            Date date = (Date) row.get("observation_time");
            calendar.setTime(date);
            int month = calendar.get(Calendar.MONTH);

            if (!byMonth.containsKey(month)) {
                byMonth.put(month, new ArrayList<>());
            }
            byMonth.get(month).add(row);
        }

        List<Map<String, Object>> aggregated = new ArrayList<>();
        for (Map.Entry<Integer, List<Map<String, Object>>> entry : byMonth.entrySet()) {
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", entry.getKey());
            monthData.put("count", entry.getValue().size());
            aggregated.add(monthData);
        }

        return aggregated;
    }

    /**
     * Direct JDBC access - resource leak
     */
    public List<String> getStationNames() {
        List<String> names = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionManager.getInstance().getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT name FROM weather_station");

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (Exception e) {
            // Swallows exception
        } finally {
            // RESOURCE LEAK: Not closing properly
            try {
                if (rs != null) rs.close();
            } catch (Exception ignored) {
            }
            // stmt and conn not closed!
        }

        return names;
    }

    /**
     * Data validation - but doesn't actually validate!
     */
    public boolean validateData(WeatherDataDTO data) {
        // Poor validation logic
        if (data == null) return false;

        // Should validate ranges, but doesn't
        return true; // Always returns true!
    }

    /**
     * Format date - uses deprecated SimpleDateFormat
     */
    public String formatDate(Date date, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * Parse date - exception swallowing
     */
    public Date parseDate(String dateStr) {
        try {
            return dateFormat.parse(dateStr);
        } catch (Exception e) {
            // Returns current date on error!
            return new Date();
        }
    }

    /**
     * Get service statistics - thread-unsafe
     */
    public Map<String, Object> getServiceStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("requestCount", requestCount); // Thread-unsafe read
        stats.put("lastRequest", lastRequestTime);
        stats.put("uptime", System.currentTimeMillis());
        return stats;
    }

    /**
     * Cleanup - but doesn't actually clean up!
     */
    public void cleanup() {
        // Should close connections, clear caches, etc.
        // But does nothing!
    }
}
