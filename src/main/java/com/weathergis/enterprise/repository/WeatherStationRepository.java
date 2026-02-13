package com.weathergis.enterprise.repository;

import com.weathergis.enterprise.model.entity.WeatherStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Weather Station Repository
 *
 * ISSUES:
 * - Mixes QueryDSL with raw SQL
 * - Inefficient queries
 */
@Repository
public interface WeatherStationRepository extends JpaRepository<WeatherStation, Long> {

    /**
     * Find by station code - no index
     */
    List<WeatherStation> findByStationCode(String stationCode);

    /**
     * Raw SQL query - potential for SQL injection if not careful
     */
    @Query(value = "SELECT * FROM weather_station WHERE active = true", nativeQuery = true)
    List<WeatherStation> findAllActive();
}
