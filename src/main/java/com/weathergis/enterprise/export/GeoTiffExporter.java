package com.weathergis.enterprise.export;

import org.springframework.stereotype.Component;

import java.io.FileOutputStream;

/**
 * GeoTiff Exporter
 *
 * ISSUES:
 * - Memory issues with large files
 * - Resource leaks
 */
@Component
@SuppressWarnings("deprecation")
public class GeoTiffExporter {

    /**
     * Export to GeoTiff - memory issues
     */
    public void exportToGeoTiff(String path, double[][] data) {
        try {
            FileOutputStream fos = new FileOutputStream(path);

            // MEMORY ISSUE: Processes entire array in memory
            for (double[] row : data) {
                for (double value : row) {
                    fos.write((int) value);
                }
            }

            // RESOURCE LEAK: Not closed!

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
