package com.weathergis.enterprise.rendering;

import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Legend Generator
 *
 * ISSUES:
 * - Thread-unsafe operations (shared Graphics2D)
 */
@Component
@SuppressWarnings("deprecation")
public class LegendGenerator {

    // Thread-unsafe shared state
    private static Graphics2D sharedGraphics;

    public BufferedImage generateLegend() {
        BufferedImage legend = new BufferedImage(200, 400, BufferedImage.TYPE_INT_RGB);
        sharedGraphics = legend.createGraphics();

        sharedGraphics.setColor(Color.WHITE);
        sharedGraphics.fillRect(0, 0, 200, 400);

        // sharedGraphics not disposed!
        return legend;
    }
}
