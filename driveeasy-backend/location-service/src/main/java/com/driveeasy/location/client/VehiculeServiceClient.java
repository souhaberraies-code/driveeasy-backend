package com.driveeasy.location.client;

import com.driveeasy.location.dto.VehiculeRemoteDTO;
import com.driveeasy.location.exception.BadRequestException;
import com.driveeasy.location.exception.ConflictException;
import com.driveeasy.location.exception.RemoteServiceException;
import com.driveeasy.location.exception.ResourceNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client HTTP load-balancé vers vehicule-service via Eureka.
 */
@Component
public class VehiculeServiceClient {

    private final RestClient restClient;

    public VehiculeServiceClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://vehicule-service").build();
    }

    public VehiculeRemoteDTO getVehicule(Long vehiculeId) {
        try {
            return restClient.get()
                    .uri("/vehicules/{id}", vehiculeId)
                    .retrieve()
                    .body(VehiculeRemoteDTO.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Véhicule introuvable (id=" + vehiculeId + ")");
        } catch (RestClientException ex) {
            throw new RemoteServiceException("vehicule-service est indisponible : " + ex.getMessage());
        }
    }

    public List<VehiculeRemoteDTO> getAllVehicules() {
        try {
            List<VehiculeRemoteDTO> list = restClient.get()
                    .uri("/vehicules")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<VehiculeRemoteDTO>>() {
                    });
            return list != null ? list : List.of();
        } catch (RestClientException ex) {
            throw new RemoteServiceException("Impossible de récupérer la liste des véhicules : " + ex.getMessage());
        }
    }

    public void changerStatut(Long vehiculeId, String statut, Integer kilometrage) {
        Map<String, Object> body = new HashMap<>();
        body.put("statut", statut);
        if (kilometrage != null) {
            body.put("kilometrage", kilometrage);
        }

        try {
            restClient.patch()
                    .uri("/vehicules/{id}/statut", vehiculeId)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Véhicule introuvable pour changement de statut (id=" + vehiculeId + ")");
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new BadRequestException("Données invalides pour le changement de statut : "
                    + ex.getResponseBodyAsString());
        } catch (HttpClientErrorException.Conflict ex) {
            throw new ConflictException("Conflit lors du changement de statut du véhicule " + vehiculeId);
        } catch (RestClientException ex) {
            throw new RemoteServiceException("Échec de la mise à jour du statut dans vehicule-service : "
                    + ex.getMessage());
        }
    }
}
