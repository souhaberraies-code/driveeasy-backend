package com.driveeasy.client.init;

import com.driveeasy.client.model.CategorieClient;
import com.driveeasy.client.model.Client;
import com.driveeasy.client.repository.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Charge un jeu de données clients initial en mémoire au démarrage.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ClientRepository clientRepository;

    public DataInitializer(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) {
        if (!clientRepository.findAll().isEmpty()) {
            return;
        }

        // Client 1 : STANDARD éligible
        clientRepository.save(new Client(
                null, "08451234", "Ben Ali", "Ahmed",
                LocalDate.of(1996, 5, 14), "ahmed.benali@driveeasy.tn",
                "+21622111222", "12 Avenue Habib Bourguiba, Tunis",
                "PERMIS-TN-1001", LocalDate.of(2029, 8, 20),
                CategorieClient.STANDARD, LocalDate.of(2025, 2, 10)
        ));

        // Client 2 : FIDELE éligible (remise 5%)
        clientRepository.save(new Client(
                null, "09123456", "Trabelsi", "Sarra",
                LocalDate.of(1992, 11, 3), "sarra.trabelsi@driveeasy.tn",
                "+21655333444", "45 Rue de la Liberté, Ariana",
                "PERMIS-TN-1002", LocalDate.of(2030, 1, 15),
                CategorieClient.FIDELE, LocalDate.of(2024, 6, 1)
        ));

        // Client 3 : VIP éligible (remise 10%)
        clientRepository.save(new Client(
                null, "07654321", "Mansouri", "Youssef",
                LocalDate.of(1985, 3, 22), "youssef.mansouri@driveeasy.tn",
                "+21698777888", "8 Impasse des Jasmins, La Marsa",
                "PERMIS-TN-1003", LocalDate.of(2028, 12, 31),
                CategorieClient.VIP, LocalDate.of(2023, 3, 18)
        ));

        // Client 4 : Non éligible (moins de 21 ans)
        clientRepository.save(new Client(
                null, "11223344", "Khelifi", "Amine",
                LocalDate.now().minusYears(19), "amine.khelifi@driveeasy.tn",
                "+21620999000", "3 Rue Ibn Khaldoun, Sousse",
                "PERMIS-TN-1004", LocalDate.of(2031, 4, 1),
                CategorieClient.STANDARD, LocalDate.of(2026, 9, 1)
        ));

        // Client 5 : Non éligible (permis expiré)
        clientRepository.save(new Client(
                null, "09887766", "Gharbi", "Nour",
                LocalDate.of(1994, 7, 9), "nour.gharbi@driveeasy.tn",
                "+21650444555", "19 Avenue de Carthage, Sfax",
                "PERMIS-TN-1005", LocalDate.of(2025, 1, 10),
                CategorieClient.STANDARD, LocalDate.of(2024, 11, 5)
        ));

        log.info("Jeu de données initial chargé : {} clients en mémoire.", clientRepository.findAll().size());
    }
}
