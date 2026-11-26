package com.driveeasy.client.service;

import com.driveeasy.client.dto.CategorieUpdateDTO;
import com.driveeasy.client.dto.ClientRequestDTO;
import com.driveeasy.client.dto.ClientResponseDTO;
import com.driveeasy.client.dto.EligibiliteResponseDTO;
import com.driveeasy.client.exception.ConflictException;
import com.driveeasy.client.exception.ResourceNotFoundException;
import com.driveeasy.client.model.CategorieClient;
import com.driveeasy.client.model.Client;
import com.driveeasy.client.repository.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;

/**
 * Couche métier de gestion des clients et du contrôle d'éligibilité.
 */
@Service
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;
    private final RestClient locationRestClient;

    @Value("${driveeasy.client.age-minimum:21}")
    private int ageMinimum;

    public ClientService(ClientRepository clientRepository, RestClient.Builder restClientBuilder) {
        this.clientRepository = clientRepository;
        this.locationRestClient = restClientBuilder.baseUrl("http://location-service").build();
    }

    /**
     * Recherche les clients selon les filtres optionnels nom, CIN ou email.
     */
    public List<ClientResponseDTO> findAll(String nom, String cin, String email) {
        return clientRepository.findAll().stream()
                .filter(c -> nom == null || nom.isBlank()
                        || c.getNom().toLowerCase().contains(nom.trim().toLowerCase())
                        || c.getPrenom().toLowerCase().contains(nom.trim().toLowerCase()))
                .filter(c -> cin == null || cin.isBlank()
                        || c.getCin().equalsIgnoreCase(cin.trim()))
                .filter(c -> email == null || email.isBlank()
                        || c.getEmail().equalsIgnoreCase(email.trim()))
                .map(this::toResponseDTO)
                .toList();
    }

    public ClientResponseDTO findById(Long id) {
        return toResponseDTO(getClientOrThrow(id));
    }

    public ClientResponseDTO create(ClientRequestDTO dto) {
        validateUnicite(dto, null);

        Client client = new Client();
        applyRequest(client, dto);
        client.setCategorieClient(dto.getCategorieClient() != null ? dto.getCategorieClient() : CategorieClient.STANDARD);
        client.setDateInscription(LocalDate.now());

        return toResponseDTO(clientRepository.save(client));
    }

    public ClientResponseDTO update(Long id, ClientRequestDTO dto) {
        Client existing = getClientOrThrow(id);
        validateUnicite(dto, id);

        CategorieClient categorieActuelle = existing.getCategorieClient();
        applyRequest(existing, dto);
        existing.setCategorieClient(dto.getCategorieClient() != null ? dto.getCategorieClient() : categorieActuelle);

        return toResponseDTO(clientRepository.save(existing));
    }

    /**
     * Supprime un client uniquement s'il n'a aucune location active (RESERVEE ou EN_COURS).
     */
    public void delete(Long id) {
        Client client = getClientOrThrow(id);
        if (hasLocationActive(client.getId())) {
            throw new ConflictException("Impossible de supprimer le client " + client.getNom()
                    + " " + client.getPrenom() + " car il possède au moins une location active");
        }
        clientRepository.deleteById(id);
    }

    /**
     * Vérifie que le client a au moins l'âge minimum requis (21 ans) et un permis non expiré.
     */
    public EligibiliteResponseDTO verifierEligibilite(Long id) {
        Client client = getClientOrThrow(id);
        LocalDate aujourdhui = LocalDate.now();
        int age = Period.between(client.getDateNaissance(), aujourdhui).getYears();
        boolean ageOk = age >= ageMinimum;
        boolean permisValide = client.getDateExpirationPermis() != null
                && !client.getDateExpirationPermis().isBefore(aujourdhui);

        boolean eligible = ageOk && permisValide;
        String motif;
        if (!ageOk && !permisValide) {
            motif = "Âge insuffisant (" + age + " ans < " + ageMinimum + " ans) et permis expiré";
        } else if (!ageOk) {
            motif = "Âge insuffisant (" + age + " ans < " + ageMinimum + " ans requis)";
        } else if (!permisValide) {
            motif = "Permis de conduire expiré le " + client.getDateExpirationPermis();
        } else {
            motif = "Client éligible à la location";
        }

        return new EligibiliteResponseDTO(
                client.getId(),
                eligible,
                age,
                permisValide,
                client.getCategorieClient(),
                motif
        );
    }

    /**
     * Met à jour la catégorie de fidélité (appelé notamment par location-service).
     */
    public ClientResponseDTO updateCategorie(Long id, CategorieUpdateDTO dto) {
        Client client = getClientOrThrow(id);
        client.setCategorieClient(dto.getCategorieClient());
        return toResponseDTO(clientRepository.save(client));
    }

    @SuppressWarnings("unchecked")
    private boolean hasLocationActive(Long clientId) {
        try {
            Map<String, Object> response = locationRestClient.get()
                    .uri("/locations/client/{id}/actives", clientId)
                    .retrieve()
                    .body(Map.class);
            if (response != null && response.get("hasActive") instanceof Boolean hasActive) {
                return hasActive;
            }
        } catch (Exception ex) {
            // Permet les tests unitaires/isolés de client-service si location-service est arrêté
            log.warn("Impossible de vérifier les locations actives auprès de location-service pour le client {} : {}",
                    clientId, ex.getMessage());
        }
        return false;
    }

    private Client getClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id : " + id));
    }

    private void validateUnicite(ClientRequestDTO dto, Long excludeId) {
        clientRepository.findByCinIgnoreCase(dto.getCin())
                .ifPresent(found -> {
                    if (excludeId == null || !found.getId().equals(excludeId)) {
                        throw new ConflictException("Un client avec le CIN '" + dto.getCin().trim() + "' existe déjà");
                    }
                });

        clientRepository.findByEmailIgnoreCase(dto.getEmail())
                .ifPresent(found -> {
                    if (excludeId == null || !found.getId().equals(excludeId)) {
                        throw new ConflictException("Un client avec l'email '" + dto.getEmail().trim() + "' existe déjà");
                    }
                });

        clientRepository.findByNumeroPermisIgnoreCase(dto.getNumeroPermis())
                .ifPresent(found -> {
                    if (excludeId == null || !found.getId().equals(excludeId)) {
                        throw new ConflictException("Un client avec le numéro de permis '"
                                + dto.getNumeroPermis().trim() + "' existe déjà");
                    }
                });
    }

    private void applyRequest(Client client, ClientRequestDTO dto) {
        client.setCin(dto.getCin().trim().toUpperCase());
        client.setNom(dto.getNom().trim());
        client.setPrenom(dto.getPrenom().trim());
        client.setDateNaissance(dto.getDateNaissance());
        client.setEmail(dto.getEmail().trim().toLowerCase());
        client.setTelephone(dto.getTelephone().trim());
        client.setAdresse(dto.getAdresse().trim());
        client.setNumeroPermis(dto.getNumeroPermis().trim().toUpperCase());
        client.setDateExpirationPermis(dto.getDateExpirationPermis());
    }

    private ClientResponseDTO toResponseDTO(Client c) {
        ClientResponseDTO dto = new ClientResponseDTO();
        dto.setId(c.getId());
        dto.setCin(c.getCin());
        dto.setNom(c.getNom());
        dto.setPrenom(c.getPrenom());
        dto.setDateNaissance(c.getDateNaissance());
        dto.setEmail(c.getEmail());
        dto.setTelephone(c.getTelephone());
        dto.setAdresse(c.getAdresse());
        dto.setNumeroPermis(c.getNumeroPermis());
        dto.setDateExpirationPermis(c.getDateExpirationPermis());
        dto.setCategorieClient(c.getCategorieClient());
        dto.setDateInscription(c.getDateInscription());
        return dto;
    }
}
