package com.weathergis.enterprise.model.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * Weather Station Entity
 *
 * ISSUES:
 * - Bidirectional relationship causing N+1 queries
 * - No unique constraint on station_code
 * - PostGIS geometry stored as String (poor design)
 * - Deprecated Date usage
 */
@Entity
@Table(name = "weather_station")
@Data
@SuppressWarnings("deprecation")
public class WeatherStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * No unique constraint - allows duplicates!
     */
    @Column(name = "station_code", length = 10)
    private String stationCode;

    @Column(name = "name")
    private String name;

    /**
     * PostGIS geometry stored as String - inefficient!
     * Should use proper geometry type
     */
    @Column(name = "location", columnDefinition = "TEXT")
    private String location; // Should be Point geometry

    @Column(name = "elevation")
    private Double elevation;

    @Column(name = "active")
    private Boolean active;

    /**
     * Deprecated Date usage
     */
    @Column(name = "installed_date")
    @Temporal(TemporalType.DATE)
    private Date installedDate;

    /**
     * Bidirectional relationship - causes N+1 query problem
     * EAGER fetch loads all observations every time!
     */
    @OneToMany(mappedBy = "station", fetch = FetchType.EAGER)
    private List<WeatherObservation> observations;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON stored as text - poor design
}
