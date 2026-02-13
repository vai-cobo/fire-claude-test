package com.weathergis.enterprise.processing;

import com.weathergis.enterprise.util.GeospatialUtils;
import org.springframework.stereotype.Component;

/**
 * Coordinate Transformer
 *
 * ISSUES:
 * - Datum confusion bugs
 * - Coordinate order confusion (lat/lon vs lon/lat)
 */
@Component
@SuppressWarnings("deprecation")
public class CoordinateTransformer {

    /**
     * Transform coordinates - datum confusion
     */
    public double[] transform(double lat, double lon, String targetCRS) {
        // BUG: Confusion about coordinate order!
        return GeospatialUtils.transformCoordinates(lon, lat, "EPSG:4326", targetCRS);
    }
}
