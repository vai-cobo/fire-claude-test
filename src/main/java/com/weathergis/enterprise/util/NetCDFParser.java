package com.weathergis.enterprise.util;

import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;
import ucar.ma2.Array;
import ucar.ma2.Index;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NetCDF File Parser for Weather Data
 *
 * CRITICAL ISSUES:
 * - Resource leaks (NetcdfFile not closed)
 * - No error handling
 * - Loads entire file to memory
 * - Deprecated APIs usage
 */
@SuppressWarnings("deprecation")
public class NetCDFParser {

    /**
     * RESOURCE LEAK: Opens NetcdfFile but never closes it!
     */
    public static Map<String, Object> parseNetCDFFile(String filePath) throws IOException {
        // RESOURCE LEAK: File opened but never closed
        NetcdfFile ncfile = NetcdfFile.open(filePath);

        Map<String, Object> data = new HashMap<>();

        // Read all variables
        List<Variable> variables = ncfile.getVariables();
        for (Variable var : variables) {
            try {
                // MEMORY ISSUE: Loads entire array to memory
                Array array = var.read();
                data.put(var.getShortName(), array);
            } catch (IOException e) {
                // Swallows exception - no error handling
            }
        }

        // FILE NOT CLOSED! - Resource leak
        return data;
    }

    /**
     * Read temperature data - resource leak
     */
    public static double[] readTemperatureData(String filePath, String varName) throws IOException {
        NetcdfFile ncfile = NetcdfFile.open(filePath);

        Variable tempVar = ncfile.findVariable(varName);
        if (tempVar == null) {
            // LEAK: File not closed before returning
            return new double[0];
        }

        Array tempArray = tempVar.read();
        int size = (int) tempArray.getSize();

        double[] temps = new double[size];
        Index index = tempArray.getIndex();

        for (int i = 0; i < size; i++) {
            temps[i] = tempArray.getDouble(index.set(i));
        }

        // FILE NOT CLOSED!
        return temps;
    }

    /**
     * Extract all data - extremely memory intensive
     */
    public static List<Map<String, Double>> extractAllData(String filePath) {
        List<Map<String, Double>> allData = new ArrayList<>();

        try {
            NetcdfFile ncfile = NetcdfFile.open(filePath);

            // MEMORY ISSUE: Loads all data into memory at once
            List<Variable> variables = ncfile.getVariables();

            // Inefficient nested loops
            for (int i = 0; i < 10000; i++) {
                Map<String, Double> dataPoint = new HashMap<>();

                for (Variable var : variables) {
                    try {
                        Array array = var.read();
                        if (i < array.getSize()) {
                            dataPoint.put(var.getShortName(), array.getDouble(i));
                        }
                    } catch (Exception e) {
                        // Swallow exception
                    }
                }

                allData.add(dataPoint);
            }

            // FILE NOT CLOSED!

        } catch (IOException e) {
            // Swallow exception
        }

        return allData;
    }

    /**
     * Parse with filter - still has resource leak
     */
    public static Map<String, Array> parseWithFilter(String filePath, String[] variableNames) {
        Map<String, Array> result = new HashMap<>();

        try {
            NetcdfFile ncfile = NetcdfFile.open(filePath);

            for (String varName : variableNames) {
                Variable var = ncfile.findVariable(varName);
                if (var != null) {
                    try {
                        result.put(varName, var.read());
                    } catch (IOException e) {
                        // Swallow
                    }
                }
            }

            // FILE NOT CLOSED!

        } catch (IOException e) {
            // Swallow exception
        }

        return result;
    }

    /**
     * Get file metadata - resource leak
     */
    public static Map<String, String> getMetadata(String filePath) {
        Map<String, String> metadata = new HashMap<>();

        try {
            NetcdfFile ncfile = NetcdfFile.open(filePath);

            metadata.put("title", ncfile.getTitle());
            metadata.put("id", ncfile.getId());
            metadata.put("location", ncfile.getLocation());

            // Get global attributes
            ncfile.getGlobalAttributes().forEach(attr -> {
                metadata.put(attr.getShortName(), attr.getStringValue());
            });

            // FILE NOT CLOSED!

        } catch (IOException e) {
            // Swallow exception
        }

        return metadata;
    }
}
