package com.weathergis.enterprise.model.domain;

import java.util.Date;

/**
 * Weather Forecast - Anemic Domain Model
 *
 * ANTI-PATTERN: Anemic domain model (no behavior, just data)
 */
@SuppressWarnings("deprecation")
public class WeatherForecast {

    private Long id;
    private String stationId;
    private Date forecastTime;
    private Date validTime;
    private Double temperature;
    private Double precipitationProbability;
    private String description;

    // Just getters/setters - no domain logic

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public Date getForecastTime() {
        return forecastTime;
    }

    public void setForecastTime(Date forecastTime) {
        this.forecastTime = forecastTime;
    }

    public Date getValidTime() {
        return validTime;
    }

    public void setValidTime(Date validTime) {
        this.validTime = validTime;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getPrecipitationProbability() {
        return precipitationProbability;
    }

    public void setPrecipitationProbability(Double precipitationProbability) {
        this.precipitationProbability = precipitationProbability;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
