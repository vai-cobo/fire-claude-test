package com.weathergis.enterprise.api.rest;

import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Map Tile Controller
 *
 * CRITICAL VULNERABILITIES:
 * - Path traversal vulnerability
 * - No input validation
 * - Allows reading arbitrary files
 * - No authentication required
 */
@RestController
@RequestMapping(value = "/api/tiles")
@SuppressWarnings("deprecation")
public class MapTileController {

    private static final String TILE_BASE_PATH = "/var/weathergis/tiles/";

    /**
     * CRITICAL PATH TRAVERSAL: Allows reading arbitrary files
     * Example attack: /api/tiles/../../etc/passwd
     */
    @RequestMapping(value = "/{filename:.+}", method = RequestMethod.GET)
    public byte[] getTile(@PathVariable String filename) {
        try {
            // VULNERABLE: No validation, allows directory traversal
            File file = new File(TILE_BASE_PATH + filename);

            // Will read ANY file if path traversal used!
            return Files.readAllBytes(file.toPath());

        } catch (IOException e) {
            throw new RuntimeException("Error reading tile", e);
        }
    }

    /**
     * CRITICAL PATH TRAVERSAL: Custom path parameter
     */
    @RequestMapping(value = "/custom", method = RequestMethod.GET)
    public byte[] getCustomTile(@RequestParam String path) {
        try {
            // VULNERABLE: Uses user-supplied path directly!
            File file = new File(path);

            return Files.readAllBytes(file.toPath());

        } catch (IOException e) {
            throw new RuntimeException("Error reading file", e);
        }
    }

    /**
     * Generate tile - path injection vulnerability
     */
    @RequestMapping(value = "/generate", method = RequestMethod.POST)
    public String generateTile(
            @RequestParam String layer,
            @RequestParam String outputPath) {

        try {
            // VULNERABLE: User controls output path
            File output = new File(outputPath);

            // Dangerous: Can write to arbitrary location
            output.createNewFile();

            return "Tile generated at: " + output.getAbsolutePath();

        } catch (IOException e) {
            throw new RuntimeException("Error generating tile", e);
        }
    }

    /**
     * Delete tile - path traversal + arbitrary file deletion
     */
    @RequestMapping(value = "/delete/{filename:.+}", method = RequestMethod.DELETE)
    public String deleteTile(@PathVariable String filename) {
        // CRITICAL: Can delete any file on system!
        File file = new File(TILE_BASE_PATH + filename);

        if (file.delete()) {
            return "Deleted: " + filename;
        } else {
            return "Failed to delete: " + filename;
        }
    }
}
