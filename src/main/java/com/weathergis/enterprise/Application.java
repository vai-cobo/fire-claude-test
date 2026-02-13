package com.weathergis.enterprise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.feign.EnableFeignClients;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application for WeatherGIS Enterprise Platform
 *
 * Legacy application using Spring Boot 1.5.22 with mixed XML/annotation config
 */
@SpringBootApplication
@EnableFeignClients
@EnableHystrix
@EnableScheduling
@ImportResource({"classpath:applicationContext.xml", "classpath:security-config.xml"})
public class Application {

    public static void main(String[] args) {
        // Deprecated System.setProperty usage for configuration
        System.setProperty("java.awt.headless", "true");
        System.setProperty("org.geotools.referencing.forceXY", "true");

        // Old Spring Boot 1.5.x startup
        SpringApplication.run(Application.class, args);
    }
}
