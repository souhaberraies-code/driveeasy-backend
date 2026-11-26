package com.driveeasy.vehicule.init;

import com.driveeasy.vehicule.model.BoiteVitesse;
import com.driveeasy.vehicule.model.Carburant;
import com.driveeasy.vehicule.model.CategorieVehicule;
import com.driveeasy.vehicule.model.StatutVehicule;
import com.driveeasy.vehicule.model.Vehicule;
import com.driveeasy.vehicule.repository.VehiculeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Charge un jeu de données de démonstration en mémoire au démarrage.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final VehiculeRepository vehiculeRepository;

    public DataInitializer(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    @Override
    public void run(String... args) {
        if (!vehiculeRepository.findAll().isEmpty()) {
            return;
        }

        vehiculeRepository.save(new Vehicule(
                null, "221-TUN-4510", "Renault", "Clio 5",
                CategorieVehicule.CITADINE, 2023, "Blanc",
                Carburant.ESSENCE, BoiteVitesse.MANUELLE, 5, 24500,
                new BigDecimal("95.00"), StatutVehicule.DISPONIBLE,
                "https://images.driveeasy.local/clio5.jpg"
        ));
        vehiculeRepository.save(new Vehicule(
                null, "234-TUN-8821", "Peugeot", "3008",
                CategorieVehicule.SUV, 2024, "Gris Titanium",
                Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, 18200,
                new BigDecimal("180.00"), StatutVehicule.DISPONIBLE,
                "https://images.driveeasy.local/peugeot3008.jpg"
        ));
        vehiculeRepository.save(new Vehicule(
                null, "219-TUN-1093", "Dacia", "Duster",
                CategorieVehicule.SUV, 2022, "Bleu Iron",
                Carburant.DIESEL, BoiteVitesse.MANUELLE, 5, 42000,
                new BigDecimal("135.00"), StatutVehicule.LOUE,
                "https://images.driveeasy.local/duster.jpg"
        ));
        vehiculeRepository.save(new Vehicule(
                null, "240-TUN-9004", "Tesla", "Model 3",
                CategorieVehicule.BERLINE, 2024, "Noir",
                Carburant.ELECTRIQUE, BoiteVitesse.AUTOMATIQUE, 5, 9500,
                new BigDecimal("260.00"), StatutVehicule.DISPONIBLE,
                "https://images.driveeasy.local/tesla-model3.jpg"
        ));
        vehiculeRepository.save(new Vehicule(
                null, "238-TUN-7745", "Mercedes", "Classe C",
                CategorieVehicule.LUXE, 2023, "Noir Obsidienne",
                Carburant.HYBRIDE, BoiteVitesse.AUTOMATIQUE, 5, 15000,
                new BigDecimal("350.00"), StatutVehicule.DISPONIBLE,
                "https://images.driveeasy.local/mercedes-c.jpg"
        ));
        vehiculeRepository.save(new Vehicule(
                null, "215-TUN-3302", "Renault", "Kangoo",
                CategorieVehicule.UTILITAIRE, 2021, "Blanc",
                Carburant.DIESEL, BoiteVitesse.MANUELLE, 2, 78000,
                new BigDecimal("110.00"), StatutVehicule.MAINTENANCE,
                "https://images.driveeasy.local/kangoo.jpg"
        ));

        log.info("Jeu de données initial chargé : {} véhicules en mémoire.", vehiculeRepository.findAll().size());
    }
}
