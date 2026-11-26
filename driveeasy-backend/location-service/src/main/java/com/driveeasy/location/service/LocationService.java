package com.driveeasy.location.service;

import com.driveeasy.location.client.ClientServiceClient;
import com.driveeasy.location.client.VehiculeServiceClient;
import com.driveeasy.location.config.LocationProperties;
import com.driveeasy.location.dto.ClientRemoteDTO;
import com.driveeasy.location.dto.EligibiliteRemoteDTO;
import com.driveeasy.location.dto.LocationDetailDTO;
import com.driveeasy.location.dto.LocationRequestDTO;
import com.driveeasy.location.dto.LocationResponseDTO;
import com.driveeasy.location.dto.PageResponseDTO;
import com.driveeasy.location.dto.RetourRequestDTO;
import com.driveeasy.location.dto.SimulationResponseDTO;
import com.driveeasy.location.dto.StatistiquesDTO;
import com.driveeasy.location.dto.TopVehiculeDTO;
import com.driveeasy.location.dto.VehiculeRemoteDTO;
import com.driveeasy.location.exception.BadRequestException;
import com.driveeasy.location.exception.ConflictException;
import com.driveeasy.location.exception.ResourceNotFoundException;
import com.driveeasy.location.model.Location;
import com.driveeasy.location.model.StatutLocation;
import com.driveeasy.location.repository.LocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Couche métier d'orchestration des locations, tarification, pénalités et compensation.
 */
@Service
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final LocationRepository locationRepository;
    private final ClientServiceClient clientServiceClient;
    private final VehiculeServiceClient vehiculeServiceClient;
    private final LocationProperties properties;

    public LocationService(LocationRepository locationRepository,
                           ClientServiceClient clientServiceClient,
                           VehiculeServiceClient vehiculeServiceClient,
                           LocationProperties properties) {
        this.locationRepository = locationRepository;
        this.clientServiceClient = clientServiceClient;
        this.vehiculeServiceClient = vehiculeServiceClient;
        this.properties = properties;
    }

    /**
     * Liste paginée avec filtres optionnels sur statut, client, véhicule et période.
     */
    public PageResponseDTO<LocationResponseDTO> findAll(int page, int size, StatutLocation statut,
                                                        Long clientId, Long vehiculeId,
                                                        LocalDate dateDebut, LocalDate dateFin) {
        if (page < 0 || size <= 0) {
            throw new BadRequestException("Les paramètres de pagination page (>=0) et size (>0) sont invalides");
        }

        List<LocationResponseDTO> filtered = locationRepository.findAll().stream()
                .filter(l -> statut == null || l.getStatut() == statut)
                .filter(l -> clientId == null || l.getClientId().equals(clientId))
                .filter(l -> vehiculeId == null || l.getVehiculeId().equals(vehiculeId))
                .filter(l -> dateDebut == null || !l.getDateFinPrevue().isBefore(dateDebut))
                .filter(l -> dateFin == null || !l.getDateDebut().isAfter(dateFin))
                .map(this::toResponseDTO)
                .toList();

        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<LocationResponseDTO> content = filtered.subList(fromIndex, toIndex);
        int totalPages = (int) Math.ceil((double) filtered.size() / size);

        return new PageResponseDTO<>(content, page, size, filtered.size(), totalPages);
    }

    /**
     * Retourne le détail enrichi d'une location en agrégeant les données client et véhicule.
     */
    public LocationDetailDTO findDetailById(Long id) {
        Location location = getLocationOrThrow(id);
        ClientRemoteDTO client = clientServiceClient.getClient(location.getClientId());
        VehiculeRemoteDTO vehicule = vehiculeServiceClient.getVehicule(location.getVehiculeId());

        LocationDetailDTO detail = new LocationDetailDTO();
        copyToResponseDTO(location, detail);
        detail.setClient(client);
        detail.setVehicule(vehicule);
        return detail;
    }

    /**
     * Simule le calcul du prix d'une location sans l'enregistrer.
     */
    public SimulationResponseDTO simuler(LocationRequestDTO request) {
        validatePeriode(request.getDateDebut(), request.getDateFinPrevue());
        ClientRemoteDTO client = clientServiceClient.getClient(request.getClientId());
        VehiculeRemoteDTO vehicule = vehiculeServiceClient.getVehicule(request.getVehiculeId());
        return calculerTarif(request.getDateDebut(), request.getDateFinPrevue(),
                client.getCategorieClient(), vehicule);
    }

    /**
     * Crée une réservation après contrôle d'éligibilité client, disponibilité véhicule et chevauchements.
     */
    public LocationResponseDTO create(LocationRequestDTO request) {
        validatePeriode(request.getDateDebut(), request.getDateFinPrevue());

        // 1. Contrôle d'éligibilité via client-service
        EligibiliteRemoteDTO eligibilite = clientServiceClient.verifierEligibilite(request.getClientId());
        if (eligibilite == null || !eligibilite.isEligible()) {
            String motif = eligibilite != null ? eligibilite.getMotif() : "Éligibilité refusée";
            throw new BadRequestException("Client non éligible à la location : " + motif);
        }

        // 2. Récupération et vérification de disponibilité du véhicule
        VehiculeRemoteDTO vehicule = vehiculeServiceClient.getVehicule(request.getVehiculeId());
        if ("MAINTENANCE".equalsIgnoreCase(vehicule.getStatut()) || "LOUE".equalsIgnoreCase(vehicule.getStatut())) {
            throw new ConflictException("Le véhicule " + vehicule.getImmatriculation()
                    + " n'est pas disponible (statut actuel : " + vehicule.getStatut() + ")");
        }

        // 3. Vérification des chevauchements sur les réservations/locations actives
        boolean chevauchement = locationRepository.findAll().stream()
                .filter(l -> l.getVehiculeId().equals(request.getVehiculeId()))
                .filter(l -> l.getStatut() == StatutLocation.RESERVEE || l.getStatut() == StatutLocation.EN_COURS)
                .anyMatch(l -> !(request.getDateFinPrevue().isBefore(l.getDateDebut())
                        || request.getDateDebut().isAfter(l.getDateFinPrevue())));

        if (chevauchement) {
            throw new ConflictException("Le véhicule " + vehicule.getImmatriculation()
                    + " est déjà réservé ou loué sur cette période");
        }

        // 4. Calcul tarifaire et enregistrement de la réservation
        SimulationResponseDTO tarif = calculerTarif(
                request.getDateDebut(),
                request.getDateFinPrevue(),
                eligibilite.getCategorieClient(),
                vehicule
        );

        Location location = new Location();
        location.setClientId(request.getClientId());
        location.setVehiculeId(request.getVehiculeId());
        location.setDateDebut(request.getDateDebut());
        location.setDateFinPrevue(request.getDateFinPrevue());
        location.setKmDepart(vehicule.getKilometrage());
        location.setPrixJournalierApplique(vehicule.getPrixJournalier());
        location.setMontantTotal(tarif.getMontantTotal());
        location.setPenalite(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        location.setStatut(StatutLocation.RESERVEE);
        location.setDateCreation(LocalDateTime.now());

        return toResponseDTO(locationRepository.save(location));
    }

    /**
     * Démarre la location (RESERVEE -> EN_COURS) et passe le véhicule à LOUE avec compensation en cas d'échec.
     */
    public LocationResponseDTO demarrer(Long id) {
        Location location = getLocationOrThrow(id);
        if (location.getStatut() != StatutLocation.RESERVEE) {
            throw new ConflictException("Seule une location au statut RESERVEE peut démarrer (statut actuel : "
                    + location.getStatut() + ")");
        }

        Location snapshot = location.copy();
        location.setStatut(StatutLocation.EN_COURS);
        locationRepository.save(location);

        try {
            vehiculeServiceClient.changerStatut(location.getVehiculeId(), "LOUE", null);
        } catch (RuntimeException ex) {
            // Compensation : on restaure le statut initial de la location pour garantir la cohérence
            log.error("Échec du passage du véhicule {} à LOUE, compensation de la location {} : {}",
                    location.getVehiculeId(), id, ex.getMessage());
            locationRepository.save(snapshot);
            throw ex;
        }

        return toResponseDTO(location);
    }

    /**
     * Enregistre le retour du véhicule, calcule les pénalités de retard, remet le véhicule à DISPONIBLE
     * et met à jour la fidélité client (FIDELE à 5 locations terminées, VIP à 15).
     */
    public LocationResponseDTO retourner(Long id, RetourRequestDTO request) {
        Location location = getLocationOrThrow(id);
        if (location.getStatut() != StatutLocation.EN_COURS) {
            throw new ConflictException("Seule une location EN_COURS peut être clôturée (statut actuel : "
                    + location.getStatut() + ")");
        }
        if (location.getKmDepart() != null && request.getKmRetour() < location.getKmDepart()) {
            throw new BadRequestException("Le kilométrage au retour (" + request.getKmRetour()
                    + ") ne peut pas être inférieur au kilométrage de départ (" + location.getKmDepart() + ")");
        }

        LocalDate dateRetour = request.getDateRetourEffectif() != null
                ? request.getDateRetourEffectif()
                : LocalDate.now();
        if (dateRetour.isBefore(location.getDateDebut())) {
            throw new BadRequestException("La date de retour effectif ne peut pas précéder la date de début");
        }

        long joursRetard = Math.max(0, ChronoUnit.DAYS.between(location.getDateFinPrevue(), dateRetour));
        BigDecimal penalite = location.getPrixJournalierApplique()
                .multiply(properties.getCoefficientPenalite())
                .multiply(BigDecimal.valueOf(joursRetard))
                .setScale(2, RoundingMode.HALF_UP);

        Location snapshot = location.copy();

        location.setDateRetourEffectif(dateRetour);
        location.setKmRetour(request.getKmRetour());
        location.setPenalite(penalite);
        location.setMontantTotal(location.getMontantTotal().add(penalite).setScale(2, RoundingMode.HALF_UP));
        location.setStatut(StatutLocation.TERMINEE);
        locationRepository.save(location);

        try {
            vehiculeServiceClient.changerStatut(location.getVehiculeId(), "DISPONIBLE", request.getKmRetour());
        } catch (RuntimeException ex) {
            // Compensation : restauration complète de l'état EN_COURS si vehicule-service échoue
            log.error("Échec de la remise à DISPONIBLE du véhicule {}, compensation de la location {} : {}",
                    location.getVehiculeId(), id, ex.getMessage());
            locationRepository.save(snapshot);
            throw ex;
        }

        // Mise à jour automatique de la catégorie de fidélité du client
        mettreAJourFideliteClient(location.getClientId());

        return toResponseDTO(location);
    }

    /**
     * Annule une location (et libère le véhicule s'il était déjà parti).
     */
    public LocationResponseDTO annuler(Long id) {
        Location location = getLocationOrThrow(id);
        if (location.getStatut() == StatutLocation.TERMINEE || location.getStatut() == StatutLocation.ANNULEE) {
            throw new ConflictException("Impossible d'annuler une location déjà " + location.getStatut());
        }

        Location snapshot = location.copy();
        boolean etaitEnCours = location.getStatut() == StatutLocation.EN_COURS;
        location.setStatut(StatutLocation.ANNULEE);
        locationRepository.save(location);

        if (etaitEnCours) {
            try {
                vehiculeServiceClient.changerStatut(location.getVehiculeId(), "DISPONIBLE", null);
            } catch (RuntimeException ex) {
                log.error("Échec de la libération du véhicule {} lors de l'annulation {}, compensation : {}",
                        location.getVehiculeId(), id, ex.getMessage());
                locationRepository.save(snapshot);
                throw ex;
            }
        }

        return toResponseDTO(location);
    }

    /**
     * Indique si un client possède au moins une location active (RESERVEE ou EN_COURS).
     */
    public boolean hasActiveLocationForClient(Long clientId) {
        return locationRepository.findAll().stream()
                .anyMatch(l -> l.getClientId().equals(clientId)
                        && (l.getStatut() == StatutLocation.RESERVEE || l.getStatut() == StatutLocation.EN_COURS));
    }

    /**
     * Calcule les indicateurs globaux : chiffre d'affaires, taux d'occupation et top véhicules.
     */
    public StatistiquesDTO getStatistiques() {
        List<Location> locations = locationRepository.findAll();
        List<VehiculeRemoteDTO> vehicules = vehiculeServiceClient.getAllVehicules();

        BigDecimal caTotal = locations.stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .map(Location::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        long terminees = locations.stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE).count();
        long enCours = locations.stream().filter(l -> l.getStatut() == StatutLocation.EN_COURS).count();
        long reservees = locations.stream().filter(l -> l.getStatut() == StatutLocation.RESERVEE).count();

        int totalVehicules = vehicules.size();
        long vehiculesLoues = vehicules.stream()
                .filter(v -> "LOUE".equalsIgnoreCase(v.getStatut()))
                .count();
        double tauxOccupation = totalVehicules > 0
                ? Math.round((vehiculesLoues * 10000.0) / totalVehicules) / 100.0
                : 0.0;

        Map<Long, VehiculeRemoteDTO> vehiculeMap = vehicules.stream()
                .collect(Collectors.toMap(VehiculeRemoteDTO::getId, v -> v, (a, b) -> a));

        List<TopVehiculeDTO> topVehicules = locations.stream()
                .filter(l -> l.getStatut() != StatutLocation.ANNULEE)
                .collect(Collectors.groupingBy(Location::getVehiculeId))
                .entrySet().stream()
                .map(entry -> {
                    Long vId = entry.getKey();
                    List<Location> locs = entry.getValue();
                    VehiculeRemoteDTO v = vehiculeMap.get(vId);
                    BigDecimal caVehicule = locs.stream()
                            .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                            .map(Location::getMontantTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new TopVehiculeDTO(
                            vId,
                            v != null ? v.getImmatriculation() : "N/A",
                            v != null ? v.getMarque() : "Inconnu",
                            v != null ? v.getModele() : "",
                            locs.size(),
                            caVehicule
                    );
                })
                .sorted(Comparator.comparingLong(TopVehiculeDTO::getNombreLocations).reversed()
                        .thenComparing(TopVehiculeDTO::getChiffreAffaires, Comparator.reverseOrder()))
                .limit(5)
                .toList();

        StatistiquesDTO stats = new StatistiquesDTO();
        stats.setChiffreAffairesTotal(caTotal);
        stats.setTotalLocations(locations.size());
        stats.setLocationsTerminees(terminees);
        stats.setLocationsEnCours(enCours);
        stats.setLocationsReservees(reservees);
        stats.setTotalVehicules(totalVehicules);
        stats.setVehiculesLoues(vehiculesLoues);
        stats.setTauxOccupationPourcent(tauxOccupation);
        stats.setTopVehicules(topVehicules);
        return stats;
    }

    private void mettreAJourFideliteClient(Long clientId) {
        long nbTerminees = locationRepository.findAll().stream()
                .filter(l -> l.getClientId().equals(clientId) && l.getStatut() == StatutLocation.TERMINEE)
                .count();

        String nouvelleCategorie = null;
        if (nbTerminees >= properties.getSeuilVip()) {
            nouvelleCategorie = "VIP";
        } else if (nbTerminees >= properties.getSeuilFidele()) {
            nouvelleCategorie = "FIDELE";
        }

        if (nouvelleCategorie != null) {
            try {
                clientServiceClient.mettreAJourCategorie(clientId, nouvelleCategorie);
            } catch (RuntimeException ex) {
                // La clôture et la libération du véhicule restent valides ; on journalise pour suivi
                log.warn("Impossible de promouvoir le client {} en {} : {}",
                        clientId, nouvelleCategorie, ex.getMessage());
            }
        }
    }

    private SimulationResponseDTO calculerTarif(LocalDate dateDebut, LocalDate dateFinPrevue,
                                                String categorieClient, VehiculeRemoteDTO vehicule) {
        long nbJours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFinPrevue));
        BigDecimal coefficientCategorie = properties.getCoefficientPourCategorie(vehicule.getCategorie());
        BigDecimal montantBrut = vehicule.getPrixJournalier()
                .multiply(BigDecimal.valueOf(nbJours))
                .multiply(coefficientCategorie)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal tauxRemise = BigDecimal.ZERO;
        if ("VIP".equalsIgnoreCase(categorieClient)) {
            tauxRemise = properties.getRemiseVip();
        } else if ("FIDELE".equalsIgnoreCase(categorieClient)) {
            tauxRemise = properties.getRemiseFidele();
        }

        BigDecimal montantRemise = montantBrut.multiply(tauxRemise).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montantTotal = montantBrut.subtract(montantRemise).setScale(2, RoundingMode.HALF_UP);

        SimulationResponseDTO sim = new SimulationResponseDTO();
        sim.setNbJours(nbJours);
        sim.setPrixJournalier(vehicule.getPrixJournalier());
        sim.setCategorieVehicule(vehicule.getCategorie());
        sim.setCoefficientCategorie(coefficientCategorie);
        sim.setCategorieClient(categorieClient != null ? categorieClient : "STANDARD");
        sim.setTauxRemise(tauxRemise);
        sim.setMontantBrut(montantBrut);
        sim.setMontantRemise(montantRemise);
        sim.setMontantTotal(montantTotal);
        return sim;
    }

    private void validatePeriode(LocalDate dateDebut, LocalDate dateFinPrevue) {
        if (dateFinPrevue.isBefore(dateDebut)) {
            throw new BadRequestException("La date de fin prévue doit être postérieure ou égale à la date de début");
        }
    }

    private Location getLocationOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable avec l'id : " + id));
    }

    private LocationResponseDTO toResponseDTO(Location location) {
        LocationResponseDTO dto = new LocationResponseDTO();
        copyToResponseDTO(location, dto);
        return dto;
    }

    private void copyToResponseDTO(Location location, LocationResponseDTO dto) {
        dto.setId(location.getId());
        dto.setClientId(location.getClientId());
        dto.setVehiculeId(location.getVehiculeId());
        dto.setDateDebut(location.getDateDebut());
        dto.setDateFinPrevue(location.getDateFinPrevue());
        dto.setDateRetourEffectif(location.getDateRetourEffectif());
        dto.setKmDepart(location.getKmDepart());
        dto.setKmRetour(location.getKmRetour());
        dto.setPrixJournalierApplique(location.getPrixJournalierApplique());
        dto.setMontantTotal(location.getMontantTotal());
        dto.setPenalite(location.getPenalite());
        dto.setStatut(location.getStatut());
        dto.setDateCreation(location.getDateCreation());
    }
}
