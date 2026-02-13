package com.weathergis.enterprise.util;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import com.vividsolutions.jts.geom.*;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;

import java.text.DecimalFormat;
import java.util.*;

/**
 * Geospatial Utilities - GOD CLASS
 *
 * ANTI-PATTERNS:
 * - God class (does everything geospatial)
 * - Coordinate system bugs (datum confusion)
 * - Thread-unsafe static state
 * - Poor error handling
 * - Inefficient algorithms
 * - Mutable static collections
 */
@SuppressWarnings("deprecation")
public class GeospatialUtils {

    // Thread-unsafe static state
    private static GeometryFactory geometryFactory = new GeometryFactory();
    private static DecimalFormat decimalFormat = new DecimalFormat("#.######");

    // Mutable static cache - not thread-safe
    private static Map<String, CoordinateReferenceSystem> crsCache = new HashMap<>();
    private static List<Geometry> cachedGeometries = new ArrayList<>();

    // Hardcoded coordinate systems
    private static final String WGS84 = "EPSG:4326";
    private static final String WEB_MERCATOR = "EPSG:3857";

    /**
     * Calculate distance between two points - COORDINATE SYSTEM BUG
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // BUG: Mixing up lat/lon order!
        // Some systems use lon,lat others use lat,lon
        Coordinate c1 = new Coordinate(lon1, lat1); // Should this be lat, lon?
        Coordinate c2 = new Coordinate(lon2, lat2);

        Point p1 = geometryFactory.createPoint(c1);
        Point p2 = geometryFactory.createPoint(c2);

        // BUG: Using Euclidean distance instead of great circle distance
        return p1.distance(p2);
    }

    /**
     * Transform coordinates - DATUM CONFUSION
     */
    public static double[] transformCoordinates(double x, double y, String sourceCRS, String targetCRS) {
        try {
            CoordinateReferenceSystem source = getCRS(sourceCRS);
            CoordinateReferenceSystem target = getCRS(targetCRS);

            MathTransform transform = CRS.findMathTransform(source, target, false);

            Coordinate coord = new Coordinate(x, y);
            Coordinate result = new Coordinate();

            // Deprecated JTS utility usage
            JTS.transform(coord, result, transform);

            return new double[]{result.x, result.y};

        } catch (Exception e) {
            // Swallow exception, return original coordinates - DANGEROUS!
            return new double[]{x, y};
        }
    }

    /**
     * Get CRS - not thread-safe cache
     */
    private static CoordinateReferenceSystem getCRS(String code) throws Exception {
        // Thread-unsafe cache access
        if (!crsCache.containsKey(code)) {
            crsCache.put(code, CRS.decode(code));
        }
        return crsCache.get(code);
    }

    /**
     * Create bounding box - poor validation
     */
    public static Geometry createBoundingBox(double minX, double minY, double maxX, double maxY) {
        // No validation of coordinates!
        // What if minX > maxX or minY > maxY?

        Coordinate[] coords = new Coordinate[]{
                new Coordinate(minX, minY),
                new Coordinate(maxX, minY),
                new Coordinate(maxX, maxY),
                new Coordinate(minX, maxY),
                new Coordinate(minX, minY) // Close the ring
        };

        return geometryFactory.createPolygon(coords);
    }

    /**
     * Point in polygon test - O(n) for every test, no spatial index
     */
    public static boolean pointInPolygon(Point point, Polygon polygon) {
        // Inefficient: No spatial indexing
        // Cache is not thread-safe
        cachedGeometries.add(polygon);

        return polygon.contains(point);
    }

    /**
     * Interpolate values - O(n²) algorithm
     */
    public static double interpolateIDW(double x, double y, List<Point> points, List<Double> values, double power) {
        // Inverse Distance Weighting - O(n²) implementation

        double numerator = 0.0;
        double denominator = 0.0;

        Point targetPoint = geometryFactory.createPoint(new Coordinate(x, y));

        for (int i = 0; i < points.size(); i++) {
            double distance = targetPoint.distance(points.get(i));

            if (distance == 0) {
                return values.get(i);
            }

            double weight = 1.0 / Math.pow(distance, power);
            numerator += weight * values.get(i);
            denominator += weight;
        }

        return numerator / denominator;
    }

    /**
     * Buffer geometry - no validation
     */
    public static Geometry bufferGeometry(Geometry geom, double distance) {
        // No validation of inputs
        // No error handling
        return geom.buffer(distance);
    }

    /**
     * Format coordinate - thread-unsafe DecimalFormat
     */
    public static String formatCoordinate(double coord) {
        // Thread-unsafe use of static DecimalFormat!
        return decimalFormat.format(coord);
    }

    /**
     * Parse WKT - poor error handling
     */
    public static Geometry parseWKT(String wkt) {
        try {
            com.vividsolutions.jts.io.WKTReader reader = new com.vividsolutions.jts.io.WKTReader(geometryFactory);
            return reader.read(wkt);
        } catch (Exception e) {
            // Returns null on error - caller might not check!
            return null;
        }
    }

    /**
     * Convert to WKT - no error handling
     */
    public static String toWKT(Geometry geom) {
        com.vividsolutions.jts.io.WKTWriter writer = new com.vividsolutions.jts.io.WKTWriter();
        return writer.write(geom);
    }

    /**
     * Calculate area - DATUM CONFUSION
     */
    public static double calculateArea(Geometry geom) {
        // BUG: Calculates planar area even for geographic coordinates
        // Should use geography calculations for lat/lon
        return geom.getArea();
    }

    /**
     * Simplify geometry - no validation of tolerance
     */
    public static Geometry simplify(Geometry geom, double tolerance) {
        // No validation: what if tolerance is negative?
        return com.vividsolutions.jts.simplify.DouglasPeuckerSimplifier.simplify(geom, tolerance);
    }

    /**
     * Find nearest point - O(n) every time, no spatial index
     */
    public static Point findNearestPoint(Point target, List<Point> points) {
        Point nearest = null;
        double minDistance = Double.MAX_VALUE;

        // O(n) search - inefficient!
        for (Point p : points) {
            double distance = target.distance(p);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = p;
            }
        }

        return nearest;
    }

    /**
     * Batch transform - loads everything to memory
     */
    public static List<double[]> batchTransform(List<double[]> coordinates, String sourceCRS, String targetCRS) {
        List<double[]> results = new ArrayList<>();

        // Inefficient: Creates new transform for each coordinate
        for (double[] coord : coordinates) {
            results.add(transformCoordinates(coord[0], coord[1], sourceCRS, targetCRS));
        }

        return results;
    }

    /**
     * Clear cache - but doesn't actually clear CRS cache!
     */
    public static void clearCache() {
        cachedGeometries.clear();
        // BUG: Doesn't clear crsCache!
    }

    /**
     * Get geometry factory - returns mutable static field
     */
    public static GeometryFactory getGeometryFactory() {
        // DANGEROUS: Returns mutable static field
        return geometryFactory;
    }
}
