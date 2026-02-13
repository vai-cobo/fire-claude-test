package com.weathergis.enterprise.dao;

import com.weathergis.enterprise.util.ConnectionManager;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Spatial Data DAO
 *
 * VULNERABILITIES:
 * - Connection leaks
 * - SQL injection
 * - Resource leaks
 */
@Repository
@SuppressWarnings("deprecation")
public class SpatialDataDAO {

    /**
     * SQL INJECTION + CONNECTION LEAK
     */
    public List<String> findIntersectingRegions(String wkt) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionManager.getInstance().getConnection();
            stmt = conn.createStatement();

            // SQL INJECTION
            String sql = "SELECT name FROM geographic_boundary WHERE ST_Intersects(boundary_geom::geometry, ST_GeomFromText('" + wkt + "', 4326))";

            rs = stmt.executeQuery(sql);

            List<String> results = new ArrayList<>();
            while (rs.next()) {
                results.add(rs.getString("name"));
            }

            return results;

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            // CONNECTION LEAK: Not closing connection!
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (Exception ignored) {
            }
        }
    }
}
