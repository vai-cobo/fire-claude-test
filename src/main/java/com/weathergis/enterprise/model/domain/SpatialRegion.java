package com.weathergis.enterprise.model.domain;

/**
 * Spatial Region - Anemic Domain Model
 */
@SuppressWarnings("deprecation")
public class SpatialRegion {

    private String id;
    private String name;
    private String boundaryWKT;
    private Double areaSqKm;

    // Anemic - just getters/setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBoundaryWKT() {
        return boundaryWKT;
    }

    public void setBoundaryWKT(String boundaryWKT) {
        this.boundaryWKT = boundaryWKT;
    }

    public Double getAreaSqKm() {
        return areaSqKm;
    }

    public void setAreaSqKm(Double areaSqKm) {
        this.areaSqKm = areaSqKm;
    }
}
