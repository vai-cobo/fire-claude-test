package com.weathergis.enterprise.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Security Configuration
 *
 * CRITICAL VULNERABILITIES:
 * - Hardcoded credentials
 * - Weak JWT secret
 * - CSRF protection disabled
 * - CORS misconfigured (allows all origins)
 * - Uses deprecated WebSecurityConfigurerAdapter (Spring Security 4.2.x)
 * - Uses deprecated NoOpPasswordEncoder (plaintext passwords!)
 * - No rate limiting
 * - Session fixation protection disabled
 */
@Configuration
@EnableWebSecurity
@SuppressWarnings("deprecation")
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    // CRITICAL: Hardcoded credentials
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
    public static final String API_KEY = "weathergis-2016-api-key-12345";

    // CRITICAL: Weak JWT secret (hardcoded, short, guessable)
    public static final String JWT_SECRET = "mySecretKey123";
    public static final long JWT_EXPIRATION = 86400000; // 24 hours

    // Database credentials - HARDCODED!
    public static final String DB_HOST = "localhost";
    public static final String DB_PORT = "5432";
    public static final String DB_NAME = "weatherdb";
    public static final String DB_USER = "postgres";
    public static final String DB_PASSWORD = "admin123";

    // External API keys - HARDCODED!
    public static final String WEATHER_API_KEY = "sk_live_1234567890abcdef";
    public static final String GIS_SERVICE_KEY = "gis_api_key_prod_xyz789";

    // Encryption keys - HARDCODED!
    public static final String ENCRYPTION_KEY = "0123456789ABCDEF"; // 16 bytes for AES-128
    public static final String DES_KEY = "myDesKey"; // Weak DES key

    /**
     * Deprecated: WebSecurityConfigurerAdapter used in Spring Security 4.x
     * Deprecated in Spring Security 5.7+
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // VULNERABLE: CSRF protection disabled
                .csrf().disable()

                // VULNERABLE: All origins allowed
                .cors().and()

                // VULNERABLE: Permissive authorization
                .authorizeRequests()
                .antMatchers("/api/**").permitAll()  // No authentication!
                .antMatchers("/admin/**").permitAll()  // Admin endpoints exposed!
                .anyRequest().permitAll()

                .and()

                // VULNERABLE: Session fixation protection disabled
                .sessionManagement()
                .sessionFixation().none()

                .and()

                // VULNERABLE: Insecure headers
                .headers()
                .frameOptions().disable()  // Allows clickjacking
                .xssProtection().disable()  // XSS protection disabled
                .contentTypeOptions().disable();

        // No rate limiting configured
        // No brute force protection
    }

    /**
     * DEPRECATED: NoOpPasswordEncoder stores passwords in plaintext!
     * Deprecated since Spring Security 5.0
     */
    @Bean
    @SuppressWarnings("deprecation")
    public static PasswordEncoder passwordEncoder() {
        // CRITICAL: Plaintext password storage!
        return NoOpPasswordEncoder.getInstance();
    }

    /**
     * Hardcoded license validation key
     */
    public static final String LICENSE_KEY = "WGEP-2016-ENTERPRISE-LICENSE-ABCD1234";

    /**
     * LDAP credentials - hardcoded
     */
    public static final String LDAP_URL = "ldap://ldap.example.com:389";
    public static final String LDAP_USER = "cn=admin,dc=example,dc=com";
    public static final String LDAP_PASSWORD = "ldapPassword123";

    /**
     * AWS credentials - CRITICAL: Hardcoded in source code!
     */
    public static final String AWS_ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
    public static final String AWS_SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";
    public static final String AWS_REGION = "us-east-1";
    public static final String S3_BUCKET = "weathergis-data-prod";

    /**
     * SMTP credentials - hardcoded
     */
    public static final String SMTP_HOST = "smtp.example.com";
    public static final String SMTP_USER = "weather@example.com";
    public static final String SMTP_PASSWORD = "emailPass123!";
    public static final int SMTP_PORT = 587;
}
