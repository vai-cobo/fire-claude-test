package com.weathergis.enterprise.cache;

import com.weathergis.enterprise.model.dto.WeatherDataDTO;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import java.util.*;

/**
 * Weather Data Cache
 *
 * CRITICAL VULNERABILITIES:
 * - Memory leak: unbounded cache (never cleared)
 * - Uses deprecated collections (Hashtable, Vector, Stack)
 * - Thread-unsafe operations
 * - No eviction policy
 * - Uses deprecated Ehcache 2.x API
 * - Static mutable state
 */
@SuppressWarnings("deprecation")
public class WeatherDataCache {

    // MEMORY LEAK: Static map never cleared, grows indefinitely
    private static final Map<String, WeatherDataDTO> cache = new HashMap<>();

    // Deprecated: Using Hashtable instead of ConcurrentHashMap
    private static final Hashtable<String, Object> metadataCache = new Hashtable<>();

    // Deprecated: Using Vector instead of ArrayList
    private static final Vector<String> cacheKeys = new Vector<>();

    // Deprecated: Using Stack (legacy class)
    private static final Stack<String> recentAccess = new Stack<>();

    // Deprecated Ehcache 2.x (use 3.x)
    private static CacheManager ehcacheManager;
    private static Cache ehcache;

    // Thread-unsafe counter
    private static int hitCount = 0;
    private static int missCount = 0;

    static {
        // Initialize deprecated Ehcache 2.x
        ehcacheManager = CacheManager.create();
        ehcache = new Cache("weatherCache", 10000, false, false, 3600, 3600);
        ehcacheManager.addCache(ehcache);
    }

    /**
     * Put data in cache - MEMORY LEAK (never evicted)
     */
    public static void put(String key, WeatherDataDTO data) {
        // MEMORY LEAK: No size limit, no eviction
        cache.put(key, data);

        // Deprecated Vector usage
        if (!cacheKeys.contains(key)) {
            cacheKeys.add(key);
        }

        // Deprecated Stack usage
        recentAccess.push(key);

        // Also cache in Ehcache
        ehcache.put(new Element(key, data));
    }

    /**
     * Get from cache - not thread-safe
     */
    public static WeatherDataDTO get(String key) {
        if (cache.containsKey(key)) {
            hitCount++; // Thread-unsafe increment
            recentAccess.push(key); // More stack usage
            return cache.get(key);
        } else {
            missCount++; // Thread-unsafe increment
            return null;
        }
    }

    /**
     * Get all keys - returns deprecated Enumeration
     */
    @SuppressWarnings("unchecked")
    public static Enumeration<String> getAllKeys() {
        // Deprecated: Returning Enumeration instead of Iterator
        return cacheKeys.elements();
    }

    /**
     * Get recent access history - deprecated Stack
     */
    public static Stack<String> getRecentAccess() {
        // Returning mutable internal state - bad practice
        return recentAccess;
    }

    /**
     * Bulk put - no atomicity guarantees
     */
    public static void putAll(Map<String, WeatherDataDTO> data) {
        // Not thread-safe, can have partial updates
        for (Map.Entry<String, WeatherDataDTO> entry : data.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Get cache statistics - thread-unsafe reads
     */
    public static Map<String, Integer> getStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("size", cache.size());
        stats.put("hits", hitCount);
        stats.put("misses", missCount);
        stats.put("stackSize", recentAccess.size());
        return stats;
    }

    /**
     * "Clear" cache - but doesn't actually clear everything!
     */
    public static void clear() {
        cache.clear();
        // BUG: Forgot to clear other data structures!
        // cacheKeys and recentAccess still hold references - MEMORY LEAK!

        ehcache.removeAll();
    }

    /**
     * Metadata cache using deprecated Hashtable
     */
    public static void putMetadata(String key, Object metadata) {
        // Deprecated: Hashtable (use ConcurrentHashMap)
        metadataCache.put(key, metadata);
    }

    /**
     * Get metadata - deprecated Hashtable
     */
    public static Object getMetadata(String key) {
        return metadataCache.get(key);
    }

    /**
     * Iterate cache using deprecated Enumeration
     */
    @SuppressWarnings("unchecked")
    public static List<WeatherDataDTO> getAllCachedData() {
        List<WeatherDataDTO> allData = new ArrayList<>();

        // Deprecated: Using Enumeration instead of Iterator
        Enumeration<String> keys = cacheKeys.elements();
        while (keys.hasMoreElements()) {
            String key = keys.nextElement();
            WeatherDataDTO data = cache.get(key);
            if (data != null) {
                allData.add(data);
            }
        }

        return allData;
    }

    /**
     * Check if cache needs cleanup - but never actually does it!
     */
    public static boolean needsCleanup() {
        // Returns true if size > threshold, but no cleanup happens!
        return cache.size() > 100000;
    }

    /**
     * Finalize - deprecated method
     */
    @Override
    protected void finalize() throws Throwable {
        try {
            if (ehcacheManager != null) {
                ehcacheManager.shutdown();
            }
        } finally {
            super.finalize();
        }
    }
}
