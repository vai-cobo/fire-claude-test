package com.weathergis.enterprise.model.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * Weather Observation Entity
 *
 * ISSUES:
 * - Uses deprecated Date instead of LocalDateTime
 * - No equals/hashCode properly implemented (Lombok @Data generates them, but based on all fields including mutable ones)
 * - Bidirectional relationship issues
 * - Uses old Lombok 1.16.18
 */
@Entity
@Table(name = "weather_observation")
@Data  // Lombok - generates getters/setters/equals/hashCode/toString
@SuppressWarnings("deprecation")
public class WeatherObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_id")
    private Integer stationId;

    /**
     * Deprecated: Using java.util.Date instead of java.time.LocalDateTime
     */
    @Column(name = "observation_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date observationTime;

    @Column(name = "temperature")
    private Double temperature;

    @Column(name = "precipitation")
    private Double precipitation;

    @Column(name = "wind_speed")
    private Double windSpeed;

    @Column(name = "wind_direction")
    private Integer windDirection;

    @Column(name = "humidity")
    private Double humidity;

    @Column(name = "pressure")
    private Double pressure;

    /**
     * Raw data stored as text - inefficient
     */
    @Column(name = "raw_data", columnDefinition = "TEXT")
    private String rawData;

    /**
     * Created/Updated timestamps using deprecated Date
     */
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    /**
     * Bidirectional relationship - can cause issues
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "station_id", insertable = false, updatable = false)
    private WeatherStation station;
}
