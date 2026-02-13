package com.weathergis.enterprise.service;

import org.geotools.map.MapContent;
import org.geotools.renderer.GTRenderer;
import org.geotools.renderer.lite.StreamingRenderer;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Map Rendering Service
 *
 * CRITICAL ISSUES:
 * - Memory leaks (BufferedImage not disposed)
 * - No resource cleanup
 * - Graphics2D not disposed
 * - MapContent not disposed
 * - Accumulates objects in static collections
 */
@Service
@SuppressWarnings("deprecation")
public class MapRenderingService {

    // MEMORY LEAK: Static collection never cleared
    private static final List<BufferedImage> imageCache = new ArrayList<>();
    private static final List<MapContent> mapContentCache = new ArrayList<>();

    // MEMORY LEAK: Static counter grows indefinitely
    private static int renderCount = 0;

    /**
     * Render map to image - MEMORY LEAK
     */
    public BufferedImage renderMap(MapContent mapContent, int width, int height) {
        renderCount++;

        // Create BufferedImage - NEVER DISPOSED!
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        // Create Graphics2D - NEVER DISPOSED!
        Graphics2D graphics = image.createGraphics();

        // Configure rendering
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GTRenderer renderer = new StreamingRenderer();
        renderer.setMapContent(mapContent);

        Rectangle imageBounds = new Rectangle(0, 0, width, height);
        renderer.paint(graphics, imageBounds, mapContent.getViewport().getBounds());

        // LEAK: Graphics2D not disposed!
        // graphics.dispose(); // MISSING!

        // LEAK: Cache images indefinitely
        imageCache.add(image);

        // LEAK: Cache map content indefinitely
        mapContentCache.add(mapContent);

        return image;
    }

    /**
     * Render and save to file - resource leaks
     */
    public void renderToFile(MapContent mapContent, String outputPath, int width, int height) throws IOException {
        BufferedImage image = renderMap(mapContent, width, height);

        // Save to file
        File outputFile = new File(outputPath);
        ImageIO.write(image, "PNG", outputFile);

        // Image not disposed!
        // MapContent not disposed!
    }

    /**
     * Render to byte array - memory intensive
     */
    public byte[] renderToBytes(MapContent mapContent, int width, int height) throws IOException {
        BufferedImage image = renderMap(mapContent, width, height);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);

        // MEMORY LEAK: BufferedImage still in cache
        return baos.toByteArray();
    }

    /**
     * Batch rendering - accumulates memory
     */
    public List<BufferedImage> renderMultiple(List<MapContent> mapContents, int width, int height) {
        List<BufferedImage> images = new ArrayList<>();

        for (MapContent mapContent : mapContents) {
            // Each call leaks memory
            BufferedImage image = renderMap(mapContent, width, height);
            images.add(image);
        }

        // Returns references to leaked images
        return images;
    }

    /**
     * Create tile - more memory leaks
     */
    public BufferedImage createTile(int zoom, int x, int y) {
        int tileSize = 256;

        // Create image - NEVER DISPOSED!
        BufferedImage tile = new BufferedImage(tileSize, tileSize, BufferedImage.TYPE_INT_RGB);

        Graphics2D g2d = tile.createGraphics();

        // Render something
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, tileSize, tileSize);

        g2d.setColor(Color.BLACK);
        g2d.drawString("Tile: " + zoom + "/" + x + "/" + y, 10, 20);

        // LEAK: Graphics2D not disposed!

        // LEAK: Add to cache
        imageCache.add(tile);

        return tile;
    }

    /**
     * Render legend - resource leaks
     */
    public BufferedImage renderLegend(int width, int height) {
        BufferedImage legend = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = legend.createGraphics();

        // Enable anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw legend
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // LEAK: Graphics2D not disposed!

        return legend;
    }

    /**
     * Get render statistics - exposes memory leaks
     */
    public String getStatistics() {
        return String.format(
                "Render count: %d, Cached images: %d, Cached map contents: %d",
                renderCount,
                imageCache.size(),
                mapContentCache.size()
        );
    }

    /**
     * Clear cache - DOESN'T ACTUALLY CLEAR PROPERLY
     */
    public void clearCache() {
        // BUG: Clears list but doesn't dispose images!
        imageCache.clear();

        // BUG: Clears list but doesn't dispose map contents!
        mapContentCache.clear();

        // Memory still leaked - objects not properly disposed!
    }

    /**
     * Create thumbnail - more leaks
     */
    public BufferedImage createThumbnail(BufferedImage source, int thumbWidth, int thumbHeight) {
        BufferedImage thumbnail = new BufferedImage(thumbWidth, thumbHeight, BufferedImage.TYPE_INT_RGB);

        Graphics2D g2d = thumbnail.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(source, 0, 0, thumbWidth, thumbHeight, null);

        // LEAK: Graphics2D not disposed!

        return thumbnail;
    }
}
