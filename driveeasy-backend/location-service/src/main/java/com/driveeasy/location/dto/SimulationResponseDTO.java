package com.driveeasy.location.dto;

import java.math.BigDecimal;

/**
 * DTO retourné lors de la simulation tarifaire d'une location.
 */
public class SimulationResponseDTO {

    private long nbJours;
    private BigDecimal prixJournalier;
    private String categorieVehicule;
    private BigDecimal coefficientCategorie;
    private String categorieClient;
    private BigDecimal tauxRemise;
    private BigDecimal montantBrut;
    private BigDecimal montantRemise;
    private BigDecimal montantTotal;

    public long getNbJours() {
        return nbJours;
    }

    public void setNbJours(long nbJours) {
        this.nbJours = nbJours;
    }

    public BigDecimal getPrixJournalier() {
        return prixJournalier;
    }

    public void setPrixJournalier(BigDecimal prixJournalier) {
        this.prixJournalier = prixJournalier;
    }

    public String getCategorieVehicule() {
        return categorieVehicule;
    }

    public void setCategorieVehicule(String categorieVehicule) {
        this.categorieVehicule = categorieVehicule;
    }

    public BigDecimal getCoefficientCategorie() {
        return coefficientCategorie;
    }

    public void setCoefficientCategorie(BigDecimal coefficientCategorie) {
        this.coefficientCategorie = coefficientCategorie;
    }

    public String getCategorieClient() {
        return categorieClient;
    }

    public void setCategorieClient(String categorieClient) {
        this.categorieClient = categorieClient;
    }

    public BigDecimal getTauxRemise() {
        return tauxRemise;
    }

    public void setTauxRemise(BigDecimal tauxRemise) {
        this.tauxRemise = tauxRemise;
    }

    public BigDecimal getMontantBrut() {
        return montantBrut;
    }

    public void setMontantBrut(BigDecimal montantBrut) {
        this.montantBrut = montantBrut;
    }

    public BigDecimal getMontantRemise() {
        return montantRemise;
    }

    public void setMontantRemise(BigDecimal montantRemise) {
        this.montantRemise = montantRemise;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }
}
