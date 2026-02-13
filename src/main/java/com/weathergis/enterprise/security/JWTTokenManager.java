package com.weathergis.enterprise.security;

import com.weathergis.enterprise.util.CryptoUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Manager
 *
 * CRITICAL VULNERABILITIES:
 * - Uses old vulnerable jjwt 0.9.0
 * - Weak JWT secret (hardcoded, short)
 * - Uses weak algorithm (HS256 with short key)
 * - No token validation
 * - No expiration checks
 * - Deprecated Date API usage
 */
@SuppressWarnings("deprecation")
public class JWTTokenManager {

    // CRITICAL: Weak, hardcoded JWT secret
    private static final String JWT_SECRET = "mySecretKey123";

    // Short expiration - but not properly validated
    private static final long EXPIRATION_TIME = 86400000; // 24 hours

    // Deprecated: HS256 is weak with short keys (should use RS256 or ES256)
    private static final SignatureAlgorithm ALGORITHM = SignatureAlgorithm.HS256;

    /**
     * Generate JWT token - weak security
     */
    public static String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("username", username);

        // Deprecated: Using old Date API
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION_TIME);

        // WEAK: Short secret key, weak algorithm
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(ALGORITHM, JWT_SECRET)  // WEAK!
                .compact();
    }

    /**
     * Generate token with custom expiration - no validation
     */
    public static String generateTokenWithExpiration(String username, long expirationMs) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMs);

        // No validation of expiration time!
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(ALGORITHM, JWT_SECRET)
                .compact();
    }

    /**
     * Parse token - NO VALIDATION!
     */
    public static Claims parseToken(String token) {
        try {
            // VULNERABLE: No signature verification!
            return Jwts.parser()
                    .setSigningKey(JWT_SECRET)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            // Swallow exception, return null
            return null;
        }
    }

    /**
     * Get username from token - no validation
     */
    public static String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * Validate token - DOESN'T ACTUALLY VALIDATE!
     */
    public static boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);

            // BUG: Doesn't check expiration!
            // BUG: Doesn't verify signature properly!
            // BUG: Doesn't check token claims!

            return claims != null;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if token is expired - but never called!
     */
    private static boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return true;
        }

        Date expiration = claims.getExpiration();
        // Deprecated: Using Date.before()
        return expiration.before(new Date());
    }

    /**
     * Refresh token - generates new token without validation
     */
    public static String refreshToken(String oldToken) {
        // VULNERABLE: Refreshes without validating old token!
        Claims claims = parseToken(oldToken);

        if (claims != null) {
            String username = claims.getSubject();
            String role = (String) claims.get("role");
            return generateToken(username, role);
        }

        return null;
    }

    /**
     * Generate API key - predictable generation
     */
    public static String generateApiKey(String username) {
        // WEAK: Predictable API key generation using MD5
        try {
            String input = username + JWT_SECRET + System.currentTimeMillis();
            return CryptoUtils.hashMD5(input);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Create token with custom claims - no validation
     */
    public static String createCustomToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION_TIME);

        // VULNERABLE: Accepts any claims without validation
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(ALGORITHM, JWT_SECRET)
                .compact();
    }

    /**
     * Decode token without verification - EXTREMELY DANGEROUS!
     */
    public static Claims decodeWithoutVerification(String token) {
        // CRITICAL: Parses JWT without verifying signature!
        // Attacker can forge tokens!
        try {
            String[] parts = token.split("\\.");
            if (parts.length > 1) {
                String payload = new String(
                        java.util.Base64.getDecoder().decode(parts[1])
                );
                // Returns unverified claims - DANGEROUS!
                return parseToken(token);
            }
        } catch (Exception e) {
            // Swallow
        }
        return null;
    }
}
