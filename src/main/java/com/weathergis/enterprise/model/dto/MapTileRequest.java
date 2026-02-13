package com.weathergis.enterprise.model.dto;

/**
 * Map Tile Request DTO
 *
 * ISSUES:
 * - No validation
 * - Public mutable fields
 */
@SuppressWarnings("deprecation")
public class MapTileRequest {

    public int zoom;
    public int x;
    public int y;
    public String layer;
    public String format;

    // No validation!

    public MapTileRequest() {
    }

    public MapTileRequest(int zoom, int x, int y, String layer) {
        this.zoom = zoom;
        this.x = x;
        this.y = y;
        this.layer = layer;
        this.format = "png";
    }
}
