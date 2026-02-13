package com.weathergis.enterprise.processing;

import org.springframework.stereotype.Component;

/**
 * Interpolation Engine
 *
 * ISSUES:
 * - O(n²) algorithms
 * - Inefficient computations
 */
@Component
@SuppressWarnings("deprecation")
public class InterpolationEngine {

    /**
     * O(n²) interpolation algorithm
     */
    public double[][] interpolate(double[][] grid, int targetSize) {
        double[][] result = new double[targetSize][targetSize];

        // O(n²) nested loops - inefficient!
        for (int i = 0; i < targetSize; i++) {
            for (int j = 0; j < targetSize; j++) {
                result[i][j] = computeValue(i, j, grid);
            }
        }

        return result;
    }

    private double computeValue(int i, int j, double[][] grid) {
        // Inefficient calculation
        return grid[i % grid.length][j % grid[0].length];
    }
}
