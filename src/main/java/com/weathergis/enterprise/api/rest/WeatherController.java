package com.weathergis.enterprise.api.rest;

import com.weathergis.enterprise.model.dto.WeatherDataDTO;
import com.weathergis.enterprise.service.WeatherDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * REST Controller for weather data queries
 *
 * VULNERABILITIES:
 * - Uses deprecated @RequestMapping with verbose method syntax
 * - SQL injection via service layer
 * - No input validation
 * - No authentication required
 */
@RestController
@RequestMapping(value = "/api/weather")
@SuppressWarnings("deprecation")
public class WeatherController {

    @Autowired
    private WeatherDataService weatherDataService;

    /**
     * Get weather data by station ID - VULNERABLE TO SQL INJECTION
     * Deprecated: Using verbose RequestMapping pattern from Spring 3.x
     */
    @RequestMapping(value = "/station/{stationId}", method = RequestMethod.GET)
    public List<WeatherDataDTO> getWeatherByStation(@PathVariable String stationId) {
        // No validation - passes directly to DAO with SQL injection
        return weatherDataService.getWeatherDataByStation(stationId);
    }

    /**
     * Search weather data - VULNERABLE TO SQL INJECTION
     */
    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public List<WeatherDataDTO> searchWeather(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        // No input validation or sanitization
        return weatherDataService.searchWeatherData(location, startDate, endDate);
    }

    /**
     * Get weather by coordinates - vulnerable to injection
     */
    @RequestMapping(value = "/coordinates", method = RequestMethod.GET)
    public WeatherDataDTO getWeatherByCoordinates(
            @RequestParam String lat,
            @RequestParam String lon,
            HttpServletRequest request) {

        // Deprecated Date usage instead of LocalDateTime
        Date timestamp = new Date();

        // User input passed directly to spatial query
        return weatherDataService.getWeatherAtCoordinates(lat, lon, timestamp);
    }

    /**
     * Admin query endpoint - DIRECT SQL INJECTION
     */
    @RequestMapping(value = "/admin/query", method = RequestMethod.POST)
    public List<Object> executeCustomQuery(@RequestBody String query) {
        // CRITICAL: Executes arbitrary SQL from user input!
        return weatherDataService.executeRawQuery(query);
    }

    /**
     * Bulk data export - no rate limiting, memory issues
     */
    @RequestMapping(value = "/export", method = RequestMethod.GET)
    public byte[] exportData(
            @RequestParam String format,
            @RequestParam(required = false) String filter) {

        // Loads entire result set into memory
        return weatherDataService.exportAllData(format, filter);
    }
}
