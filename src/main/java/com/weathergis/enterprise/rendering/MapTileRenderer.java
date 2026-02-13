package com.weathergis.enterprise.rendering;

import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Map Tile Renderer
 *
 * ISSUES:
 * - Memory leaks (BufferedImage/Graphics2D not disposed)
 * - Thread-unsafe operations
 */
@Component
@SuppressWarnings("deprecation")
public class MapTileRenderer {

    // Static cache - memory leak
    private static BufferedImage cachedTile;

    /**
     * MEMORY LEAK: Graphics2D not disposed
     */
    public BufferedImage renderTile(int zoom, int x, int y) {
        BufferedImage tile = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = tile.createGraphics();

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, 256, 256);

        // LEAK: g2d.dispose() not called!

        cachedTile = tile; // Memory leak
        return tile;
    }
}
