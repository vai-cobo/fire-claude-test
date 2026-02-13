package com.weathergis.enterprise.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Data Ingestion Service
 *
 * ISSUES:
 * - Loads entire files to memory
 * - No streaming
 * - Memory exhaustion risk
 */
@Service
@SuppressWarnings("deprecation")
public class DataIngestionService {

    /**
     * Ingest file - MEMORY ISSUE: Loads entire file to memory
     */
    public void ingestFile(String filePath) throws IOException {
        // MEMORY ISSUE: Reads entire file at once!
        List<String> lines = Files.readAllLines(Paths.get(filePath));

        // Process all lines in memory
        for (String line : lines) {
            processLine(line);
        }
    }

    private void processLine(String line) {
        // Stub processing
    }
}
