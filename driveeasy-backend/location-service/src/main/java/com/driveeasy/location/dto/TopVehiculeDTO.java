package com.driveeasy.location.dto;

import java.math.BigDecimal;

/**
 * Représente un véhicule dans le classement des véhicules les plus loués.
 */
public class TopVehiculeDTO {

    private Long vehiculeId;
    private String immatriculation;
    private String marque;
    private String modele;
    private long nombreLocations;
    private BigDecimal chiffreAffaires;

    public TopVehiculeDTO() {
    }

    public TopVehiculeDTO(Long vehiculeId, String immatriculation, String marque, String modele,
                          long nombreLocations, BigDecimal chiffreAffaires) {
        this.vehiculeId = vehiculeId;
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.nombreLocations = nombreLocations;
        this.chiffreAffaires = chiffreAffaires;
    }

    public Long getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(Long vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public long getNombreLocations() {
        return nombreLocations;
    }

    public void setNombreLocations(long nombreLocations) {
        this.nombreLocations = nombreLocations;
    }

    public BigDecimal getChiffreAffaires() {
        return chiffreAffaires;
    }

    public void setChiffreAffaires(BigDecimal chiffreAffaires) {
        this.chiffreAffaires = chiffreAffaires;
    }
}
