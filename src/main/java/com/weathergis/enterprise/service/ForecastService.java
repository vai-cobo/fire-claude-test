package com.weathergis.enterprise.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Forecast Service
 *
 * ISSUES:
 * - No caching
 * - Integer overflow issues
 * - Inefficient algorithms
 */
@Service
@SuppressWarnings("deprecation")
public class ForecastService {

    /**
     * Generate forecast - no caching
     */
    public List<Double> generateForecast(String stationId, int days) {
        List<Double> forecast = new ArrayList<>();

        // INEFFICIENT: Recalculates every time, no caching
        for (int i = 0; i < days; i++) {
            // Stub calculation
            forecast.add(20.0 + (i * 0.5));
        }

        return forecast;
    }

    /**
     * Calculate total - integer overflow risk
     */
    public int calculateTotal(int[] values) {
        int total = 0;

        // OVERFLOW: No overflow check
        for (int value : values) {
            total += value;
        }

        return total;
    }
}
