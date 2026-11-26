package com.driveeasy.location.init;

import com.driveeasy.location.model.Location;
import com.driveeasy.location.model.StatutLocation;
import com.driveeasy.location.repository.LocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Charge un jeu de données initial cohérent avec client-service et vehicule-service.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final LocationRepository locationRepository;

    public DataInitializer(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Override
    public void run(String... args) {
        if (!locationRepository.findAll().isEmpty()) {
            return;
        }

        // Location 1 : TERMINEE (client 2 FIDELE, véhicule 1 Renault Clio 5)
        locationRepository.save(new Location(
                null, 2L, 1L,
                LocalDate.now().minusDays(10),
                LocalDate.now().minusDays(7),
                LocalDate.now().minusDays(7),
                24000, 24500,
                new BigDecimal("95.00"),
                new BigDecimal("270.75"),
                BigDecimal.ZERO.setScale(2),
                StatutLocation.TERMINEE,
                LocalDateTime.now().minusDays(12)
        ));

        // Location 2 : EN_COURS (client 3 VIP, véhicule 3 Dacia Duster déjà au statut LOUE)
        locationRepository.save(new Location(
                null, 3L, 3L,
                LocalDate.now().minusDays(2),
                LocalDate.now().plusDays(3),
                null,
                42000, null,
                new BigDecimal("135.00"),
                new BigDecimal("698.63"),
                BigDecimal.ZERO.setScale(2),
                StatutLocation.EN_COURS,
                LocalDateTime.now().minusDays(4)
        ));

        // Location 3 : RESERVEE (client 1 STANDARD, véhicule 2 Peugeot 3008)
        locationRepository.save(new Location(
                null, 1L, 2L,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(8),
                null,
                18200, null,
                new BigDecimal("180.00"),
                new BigDecimal("621.00"),
                BigDecimal.ZERO.setScale(2),
                StatutLocation.RESERVEE,
                LocalDateTime.now().minusDays(1)
        ));

        log.info("Jeu de données initial chargé : {} locations en mémoire.", locationRepository.findAll().size());
    }
}
