package com.driveeasy.location.controller;

import com.driveeasy.location.dto.LocationDetailDTO;
import com.driveeasy.location.dto.LocationRequestDTO;
import com.driveeasy.location.dto.LocationResponseDTO;
import com.driveeasy.location.dto.PageResponseDTO;
import com.driveeasy.location.dto.RetourRequestDTO;
import com.driveeasy.location.dto.SimulationResponseDTO;
import com.driveeasy.location.dto.StatistiquesDTO;
import com.driveeasy.location.model.StatutLocation;
import com.driveeasy.location.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/**
 * Contrôleur REST exposant le cycle de vie des locations et les statistiques.
 */
@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<LocationResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutLocation statut,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long vehiculeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(locationService.findAll(page, size, statut, clientId, vehiculeId, dateDebut, dateFin));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesDTO> getStatistiques() {
        return ResponseEntity.ok(locationService.getStatistiques());
    }

    @GetMapping("/client/{clientId}/actives")
    public ResponseEntity<Map<String, Boolean>> hasActiveForClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(Map.of("hasActive", locationService.hasActiveLocationForClient(clientId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationDetailDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.findDetailById(id));
    }

    @PostMapping
    public ResponseEntity<LocationResponseDTO> create(@Valid @RequestBody LocationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.create(request));
    }

    @PostMapping("/simulation")
    public ResponseEntity<SimulationResponseDTO> simuler(@Valid @RequestBody LocationRequestDTO request) {
        return ResponseEntity.ok(locationService.simuler(request));
    }

    @PatchMapping("/{id}/depart")
    public ResponseEntity<LocationResponseDTO> depart(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.demarrer(id));
    }

    @PatchMapping("/{id}/retour")
    public ResponseEntity<LocationResponseDTO> retour(@PathVariable Long id,
                                                      @Valid @RequestBody RetourRequestDTO request) {
        return ResponseEntity.ok(locationService.retourner(id, request));
    }

    @PatchMapping("/{id}/annulation")
    public ResponseEntity<LocationResponseDTO> annulation(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.annuler(id));
    }
}
