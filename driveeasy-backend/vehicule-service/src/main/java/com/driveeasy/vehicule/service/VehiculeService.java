package com.driveeasy.vehicule.service;

import com.driveeasy.vehicule.dto.StatutUpdateDTO;
import com.driveeasy.vehicule.dto.VehiculeRequestDTO;
import com.driveeasy.vehicule.dto.VehiculeResponseDTO;
import com.driveeasy.vehicule.exception.BadRequestException;
import com.driveeasy.vehicule.exception.ConflictException;
import com.driveeasy.vehicule.exception.ResourceNotFoundException;
import com.driveeasy.vehicule.model.Carburant;
import com.driveeasy.vehicule.model.CategorieVehicule;
import com.driveeasy.vehicule.model.StatutVehicule;
import com.driveeasy.vehicule.model.Vehicule;
import com.driveeasy.vehicule.repository.VehiculeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;

/**
 * Couche métier de gestion du parc automobile.
 */
@Service
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;

    @Value("${driveeasy.vehicule.annee-minimum:1990}")
    private int anneeMinimum;

    public VehiculeService(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    /**
     * Retourne la liste des véhicules filtrée selon les critères optionnels.
     */
    public List<VehiculeResponseDTO> findAll(CategorieVehicule categorie, Carburant carburant,
                                             StatutVehicule statut, BigDecimal prixMax) {
        return vehiculeRepository.findAll().stream()
                .filter(v -> categorie == null || v.getCategorie() == categorie)
                .filter(v -> carburant == null || v.getCarburant() == carburant)
                .filter(v -> statut == null || v.getStatut() == statut)
                .filter(v -> prixMax == null || v.getPrixJournalier().compareTo(prixMax) <= 0)
                .map(this::toResponseDTO)
                .toList();
    }

    public VehiculeResponseDTO findById(Long id) {
        Vehicule vehicule = getVehiculeOrThrow(id);
        return toResponseDTO(vehicule);
    }

    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        validateMetier(dto, null);

        Vehicule vehicule = new Vehicule();
        applyRequest(vehicule, dto);
        // Par défaut, un nouveau véhicule est disponible
        vehicule.setStatut(dto.getStatut() != null ? dto.getStatut() : StatutVehicule.DISPONIBLE);

        return toResponseDTO(vehiculeRepository.save(vehicule));
    }

    public VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto) {
        Vehicule existing = getVehiculeOrThrow(id);
        validateMetier(dto, id);

        StatutVehicule statutActuel = existing.getStatut();
        applyRequest(existing, dto);
        if (dto.getStatut() != null) {
            existing.setStatut(dto.getStatut());
        } else {
            existing.setStatut(statutActuel);
        }

        return toResponseDTO(vehiculeRepository.save(existing));
    }

    public void delete(Long id) {
        Vehicule vehicule = getVehiculeOrThrow(id);
        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new ConflictException("Impossible de supprimer le véhicule " + vehicule.getImmatriculation()
                    + " car il est actuellement loué");
        }
        vehiculeRepository.deleteById(id);
    }

    /**
     * Met à jour le statut (et éventuellement le kilométrage au retour) d'un véhicule.
     */
    public VehiculeResponseDTO updateStatut(Long id, StatutUpdateDTO dto) {
        Vehicule vehicule = getVehiculeOrThrow(id);
        if (dto.getKilometrage() != null) {
            if (dto.getKilometrage() < vehicule.getKilometrage()) {
                throw new BadRequestException("Le nouveau kilométrage (" + dto.getKilometrage()
                        + ") ne peut pas être inférieur au kilométrage actuel (" + vehicule.getKilometrage() + ")");
            }
            vehicule.setKilometrage(dto.getKilometrage());
        }
        vehicule.setStatut(dto.getStatut());
        return toResponseDTO(vehiculeRepository.save(vehicule));
    }

    /**
     * Retourne les véhicules disponibles pour une période donnée.
     */
    public List<VehiculeResponseDTO> findDisponibles(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new BadRequestException("Les paramètres dateDebut et dateFin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new BadRequestException("La date de fin doit être postérieure ou égale à la date de début");
        }
        return vehiculeRepository.findAll().stream()
                .filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE)
                .map(this::toResponseDTO)
                .toList();
    }

    private Vehicule getVehiculeOrThrow(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + id));
    }

    private void validateMetier(VehiculeRequestDTO dto, Long excludeId) {
        int anneeCourante = Year.now().getValue();
        if (dto.getAnnee() < anneeMinimum || dto.getAnnee() > anneeCourante) {
            throw new BadRequestException("L'année du véhicule doit être comprise entre "
                    + anneeMinimum + " et " + anneeCourante);
        }
        if (dto.getPrixJournalier().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le prix journalier doit être strictement positif");
        }

        vehiculeRepository.findByImmatriculationIgnoreCase(dto.getImmatriculation())
                .ifPresent(found -> {
                    if (excludeId == null || !found.getId().equals(excludeId)) {
                        throw new ConflictException("Un véhicule avec l'immatriculation '"
                                + dto.getImmatriculation().trim() + "' existe déjà");
                    }
                });
    }

    private void applyRequest(Vehicule vehicule, VehiculeRequestDTO dto) {
        vehicule.setImmatriculation(dto.getImmatriculation().trim().toUpperCase());
        vehicule.setMarque(dto.getMarque().trim());
        vehicule.setModele(dto.getModele().trim());
        vehicule.setCategorie(dto.getCategorie());
        vehicule.setAnnee(dto.getAnnee());
        vehicule.setCouleur(dto.getCouleur().trim());
        vehicule.setCarburant(dto.getCarburant());
        vehicule.setBoite(dto.getBoite());
        vehicule.setNbPlaces(dto.getNbPlaces());
        vehicule.setKilometrage(dto.getKilometrage());
        vehicule.setPrixJournalier(dto.getPrixJournalier());
        vehicule.setImageUrl(dto.getImageUrl());
    }

    private VehiculeResponseDTO toResponseDTO(Vehicule v) {
        VehiculeResponseDTO dto = new VehiculeResponseDTO();
        dto.setId(v.getId());
        dto.setImmatriculation(v.getImmatriculation());
        dto.setMarque(v.getMarque());
        dto.setModele(v.getModele());
        dto.setCategorie(v.getCategorie());
        dto.setAnnee(v.getAnnee());
        dto.setCouleur(v.getCouleur());
        dto.setCarburant(v.getCarburant());
        dto.setBoite(v.getBoite());
        dto.setNbPlaces(v.getNbPlaces());
        dto.setKilometrage(v.getKilometrage());
        dto.setPrixJournalier(v.getPrixJournalier());
        dto.setStatut(v.getStatut());
        dto.setImageUrl(v.getImageUrl());
        return dto;
    }
}
