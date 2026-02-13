package com.weathergis.enterprise.processing;

import org.springframework.stereotype.Component;

/**
 * Gridded Data Converter
 *
 * ISSUES:
 * - Memory intensive operations
 * - Loads entire datasets to memory
 */
@Component
@SuppressWarnings("deprecation")
public class GriddedDataConverter {

    /**
     * Convert data - memory intensive
     */
    public double[][][] convertToGrid(double[] flatData, int width, int height, int depth) {
        // MEMORY ISSUE: Allocates large 3D array
        double[][][] grid = new double[width][height][depth];

        int index = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (int k = 0; k < depth; k++) {
                    if (index < flatData.length) {
                        grid[i][j][k] = flatData[index++];
                    }
                }
            }
        }

        return grid;
    }
}
