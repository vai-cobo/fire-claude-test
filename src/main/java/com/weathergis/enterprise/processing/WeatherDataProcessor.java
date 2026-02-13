package com.weathergis.enterprise.processing;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Weather Data Processor
 *
 * ISSUES:
 * - Blocking operations on main thread
 * - No async processing
 */
@Component
@SuppressWarnings("deprecation")
public class WeatherDataProcessor {

    /**
     * Blocking operation
     */
    public void processData(List<Double> data) {
        // Simulate blocking operation
        for (Double value : data) {
            // Slow processing
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                // Swallow
            }
        }
    }
}
