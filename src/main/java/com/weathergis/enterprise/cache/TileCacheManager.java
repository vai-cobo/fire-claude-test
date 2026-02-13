package com.weathergis.enterprise.cache;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Tile Cache Manager
 *
 * ISSUES:
 * - No eviction policy
 * - Unbounded cache
 * - Thread-unsafe
 */
@Component
@SuppressWarnings("deprecation")
public class TileCacheManager {

    // MEMORY LEAK: No eviction policy, grows indefinitely
    private static final Map<String, byte[]> tileCache = new HashMap<>();

    // Thread-unsafe counter
    private static int accessCount = 0;

    /**
     * Put tile - no size limit
     */
    public void putTile(String key, byte[] tileData) {
        // NO SIZE LIMIT!
        tileCache.put(key, tileData);
        accessCount++; // Thread-unsafe
    }

    /**
     * Get tile
     */
    public byte[] getTile(String key) {
        accessCount++; // Thread-unsafe
        return tileCache.get(key);
    }

    /**
     * Get cache size
     */
    public int getCacheSize() {
        return tileCache.size();
    }

    /**
     * Clear cache - but never called!
     */
    public void clearCache() {
        tileCache.clear();
    }
}
