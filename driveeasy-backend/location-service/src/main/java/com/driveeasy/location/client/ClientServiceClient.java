package com.driveeasy.location.client;

import com.driveeasy.location.dto.ClientRemoteDTO;
import com.driveeasy.location.dto.EligibiliteRemoteDTO;
import com.driveeasy.location.exception.BadRequestException;
import com.driveeasy.location.exception.ConflictException;
import com.driveeasy.location.exception.RemoteServiceException;
import com.driveeasy.location.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Client HTTP load-balancé vers client-service via Eureka.
 */
@Component
public class ClientServiceClient {

    private final RestClient restClient;

    public ClientServiceClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("http://client-service").build();
    }

    public ClientRemoteDTO getClient(Long clientId) {
        try {
            return restClient.get()
                    .uri("/clients/{id}", clientId)
                    .retrieve()
                    .body(ClientRemoteDTO.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Client introuvable (id=" + clientId + ")");
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new BadRequestException("Requête invalide vers client-service : " + ex.getResponseBodyAsString());
        } catch (RestClientException ex) {
            throw new RemoteServiceException("client-service est indisponible : " + ex.getMessage());
        }
    }

    public EligibiliteRemoteDTO verifierEligibilite(Long clientId) {
        try {
            return restClient.get()
                    .uri("/clients/{id}/eligibilite", clientId)
                    .retrieve()
                    .body(EligibiliteRemoteDTO.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Client introuvable pour contrôle d'éligibilité (id=" + clientId + ")");
        } catch (RestClientException ex) {
            throw new RemoteServiceException("Impossible de contacter client-service pour vérifier l'éligibilité : "
                    + ex.getMessage());
        }
    }

    public void mettreAJourCategorie(Long clientId, String categorieClient) {
        try {
            restClient.patch()
                    .uri("/clients/{id}/categorie", clientId)
                    .body(Map.of("categorieClient", categorieClient))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Client introuvable lors de la mise à jour de catégorie (id=" + clientId + ")");
        } catch (HttpClientErrorException.Conflict ex) {
            throw new ConflictException("Conflit lors de la mise à jour de catégorie du client " + clientId);
        } catch (RestClientException ex) {
            throw new RemoteServiceException("Impossible de mettre à jour la catégorie client : " + ex.getMessage());
        }
    }
}
