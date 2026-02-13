package com.weathergis.enterprise.model.entity;

import lombok.Data;

import javax.persistence.*;

/**
 * Geographic Boundary Entity
 *
 * ISSUES:
 * - PostGIS geometry stored as String
 * - Poor normalization
 */
@Entity
@Table(name = "geographic_boundary")
@Data
@SuppressWarnings("deprecation")
public class GeographicBoundary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "boundary_type")
    private String boundaryType;

    /**
     * POOR DESIGN: Geometry stored as TEXT/WKT instead of proper GEOMETRY type
     */
    @Column(name = "boundary_geom", columnDefinition = "TEXT")
    private String boundaryGeom;

    @Column(name = "area_sqkm")
    private Double areaSqkm;

    @Column(name = "population")
    private Integer population;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;
}
