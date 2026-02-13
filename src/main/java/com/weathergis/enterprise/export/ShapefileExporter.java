package com.weathergis.enterprise.export;

import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Shapefile Exporter
 *
 * VULNERABILITIES:
 * - Path injection
 * - Resource leaks
 */
@Component
@SuppressWarnings("deprecation")
public class ShapefileExporter {

    /**
     * PATH INJECTION: User controls file path
     */
    public void exportToShapefile(String outputPath, Object data) {
        try {
            // VULNERABLE: No validation of output path
            File file = new File(outputPath);
            FileOutputStream fos = new FileOutputStream(file);

            // Write data (stub)
            fos.write("SHAPEFILE DATA".getBytes());

            // RESOURCE LEAK: Stream not closed!

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
