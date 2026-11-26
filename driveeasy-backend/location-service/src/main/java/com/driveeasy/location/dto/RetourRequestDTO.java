package com.driveeasy.location.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/**
 * DTO utilisé lors du retour d'un véhicule.
 */
public class RetourRequestDTO {

    @NotNull(message = "Le kilométrage au retour est obligatoire")
    @PositiveOrZero(message = "Le kilométrage au retour ne peut pas être négatif")
    private Integer kmRetour;

    private LocalDate dateRetourEffectif;

    public Integer getKmRetour() {
        return kmRetour;
    }

    public void setKmRetour(Integer kmRetour) {
        this.kmRetour = kmRetour;
    }

    public LocalDate getDateRetourEffectif() {
        return dateRetourEffectif;
    }

    public void setDateRetourEffectif(LocalDate dateRetourEffectif) {
        this.dateRetourEffectif = dateRetourEffectif;
    }
}
