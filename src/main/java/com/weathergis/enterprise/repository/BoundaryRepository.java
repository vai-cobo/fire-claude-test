package com.weathergis.enterprise.repository;

import com.weathergis.enterprise.model.entity.GeographicBoundary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Boundary Repository
 *
 * ISSUES:
 * - Cartesian product queries (missing JOIN conditions)
 */
@Repository
public interface BoundaryRepository extends JpaRepository<GeographicBoundary, Long> {

    /**
     * Find by boundary type
     */
    List<GeographicBoundary> findByBoundaryType(String boundaryType);

    /**
     * CARTESIAN PRODUCT: Missing proper join conditions
     */
    @Query(value = "SELECT b.* FROM geographic_boundary b, weather_station s WHERE b.population > 1000", nativeQuery = true)
    List<GeographicBoundary> findLargeRegions();
}
