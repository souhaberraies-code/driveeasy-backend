package com.driveeasy.location.dto;

/**
 * DTO enrichi pour GET /locations/{id} agrégeant la location, le client et le véhicule.
 */
public class LocationDetailDTO extends LocationResponseDTO {

    private ClientRemoteDTO client;
    private VehiculeRemoteDTO vehicule;

    public ClientRemoteDTO getClient() {
        return client;
    }

    public void setClient(ClientRemoteDTO client) {
        this.client = client;
    }

    public VehiculeRemoteDTO getVehicule() {
        return vehicule;
    }

    public void setVehicule(VehiculeRemoteDTO vehicule) {
        this.vehicule = vehicule;
    }
}
