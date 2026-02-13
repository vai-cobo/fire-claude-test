package com.weathergis.enterprise.security;

import com.weathergis.enterprise.util.XMLConfigParser;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Map;

/**
 * License Validator
 *
 * VULNERABILITIES:
 * - Path traversal
 * - XXE vulnerability (XML parsing)
 */
@Component
@SuppressWarnings("deprecation")
public class LicenseValidator {

    /**
     * Validate license - PATH TRAVERSAL + XXE
     */
    public boolean validateLicense(String licensePath) {
        try {
            // VULNERABLE: Path traversal - no validation
            File licenseFile = new File(licensePath);

            // VULNERABLE: XXE via XML parsing
            Map<String, String> license = XMLConfigParser.parseConfig(licenseFile.getAbsolutePath());

            String key = license.get("key");

            // Weak validation
            return "WGEP-2016-ENTERPRISE-LICENSE-ABCD1234".equals(key);

        } catch (Exception e) {
            return false;
        }
    }
}
