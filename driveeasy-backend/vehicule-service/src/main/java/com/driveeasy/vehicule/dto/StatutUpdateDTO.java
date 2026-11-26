package com.driveeasy.vehicule.dto;

import com.driveeasy.vehicule.model.StatutVehicule;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * DTO pour la mise à jour du statut d'un véhicule (notamment via location-service).
 */
public class StatutUpdateDTO {

    @NotNull(message = "Le nouveau statut est obligatoire")
    private StatutVehicule statut;

    @PositiveOrZero(message = "Le kilométrage ne peut pas être négatif")
    private Integer kilometrage;

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }

    public Integer getKilometrage() {
        return kilometrage;
    }

    public void setKilometrage(Integer kilometrage) {
        this.kilometrage = kilometrage;
    }
}
