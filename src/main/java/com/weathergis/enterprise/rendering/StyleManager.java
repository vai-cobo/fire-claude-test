package com.weathergis.enterprise.rendering;

import com.weathergis.enterprise.util.XMLConfigParser;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Style Manager
 *
 * VULNERABILITIES:
 * - XXE vulnerability via XMLConfigParser
 */
@Component
@SuppressWarnings("deprecation")
public class StyleManager {

    /**
     * Load style - XXE vulnerability
     */
    public Map<String, String> loadStyle(String stylePath) {
        try {
            // VULNERABLE: XML parsing with XXE
            return XMLConfigParser.parseConfig(stylePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
