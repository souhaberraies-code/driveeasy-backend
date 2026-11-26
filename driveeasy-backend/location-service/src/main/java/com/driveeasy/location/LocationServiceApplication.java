package com.driveeasy.location;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Point d'entrée du microservice location-service.
 * Orchestre le cycle de vie des locations et communique avec client-service et vehicule-service.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class LocationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocationServiceApplication.class, args);
    }
}
