package com.weathergis.enterprise.integration;

import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * External Weather API Client
 *
 * DEPRECATED: Uses Spring Cloud Feign (deprecated, use OpenFeign)
 * Old Spring Cloud Dalston.SR5
 */
@FeignClient(name = "weatherApi", url = "${weather.api.url}")
@SuppressWarnings("deprecation")
public interface ExternalWeatherAPIClient {

    /**
     * Deprecated: Using old RequestMapping pattern
     */
    @RequestMapping(value = "/weather", method = RequestMethod.GET)
    String getWeather(@RequestParam("location") String location, @RequestParam("apiKey") String apiKey);

    @RequestMapping(value = "/forecast", method = RequestMethod.GET)
    String getForecast(@RequestParam("location") String location);
}
