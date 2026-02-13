package com.weathergis.enterprise.model.dto;

import java.io.Serializable;

/**
 * Weather Data DTO
 *
 * ANTI-PATTERNS:
 * - Mutable public fields (no encapsulation)
 * - No validation
 * - Implements Serializable (potential security issue with deserialization)
 * - No builder pattern
 */
@SuppressWarnings("deprecation")
public class WeatherDataDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // ANTI-PATTERN: Public mutable fields
    public String stationId;
    public String timestamp;
    public double temperature;
    public double precipitation;
    public double windSpeed;
    public int windDirection;
    public double humidity;
    public double pressure;
    public String rawData;

    /**
     * No-arg constructor
     */
    public WeatherDataDTO() {
    }

    /**
     * All-args constructor - too many parameters
     */
    public WeatherDataDTO(String stationId, String timestamp, double temperature,
                          double precipitation, double windSpeed, int windDirection,
                          double humidity, double pressure, String rawData) {
        this.stationId = stationId;
        this.timestamp = timestamp;
        this.temperature = temperature;
        this.precipitation = precipitation;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.humidity = humidity;
        this.pressure = pressure;
        this.rawData = rawData;
    }

    // Getters and setters - verbose

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(double precipitation) {
        this.precipitation = precipitation;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public int getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(int windDirection) {
        this.windDirection = windDirection;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getPressure() {
        return pressure;
    }

    public void setPressure(double pressure) {
        this.pressure = pressure;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }
}
