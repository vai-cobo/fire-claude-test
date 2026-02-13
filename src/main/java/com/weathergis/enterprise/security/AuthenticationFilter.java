package com.weathergis.enterprise.security;

import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Authentication Filter
 *
 * VULNERABILITIES:
 * - Timing attacks (string comparison not constant-time)
 * - No rate limiting
 * - Weak authentication logic
 */
@SuppressWarnings("deprecation")
public class AuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader("X-API-Key");

        if (apiKey != null) {
            // TIMING ATTACK: String comparison not constant-time
            if (apiKey.equals("weathergis-2016-api-key-12345")) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        // NO RATE LIMITING!

        response.setStatus(401);
        response.getWriter().write("Unauthorized");
    }
}
