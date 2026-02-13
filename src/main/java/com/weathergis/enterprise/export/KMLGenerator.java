package com.weathergis.enterprise.export;

import org.springframework.stereotype.Component;

/**
 * KML Generator
 *
 * ISSUES:
 * - No streaming, loads everything to memory
 * - Poor XML generation
 */
@Component
@SuppressWarnings("deprecation")
public class KMLGenerator {

    /**
     * Generate KML - memory intensive
     */
    public String generateKML(Object[] features) {
        StringBuilder kml = new StringBuilder();

        kml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        kml.append("<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n");
        kml.append("<Document>\n");

        // MEMORY ISSUE: Builds entire KML in memory
        for (Object feature : features) {
            kml.append("  <Placemark>\n");
            kml.append("    <name>").append(feature.toString()).append("</name>\n");
            kml.append("  </Placemark>\n");
        }

        kml.append("</Document>\n");
        kml.append("</kml>");

        return kml.toString();
    }
}
