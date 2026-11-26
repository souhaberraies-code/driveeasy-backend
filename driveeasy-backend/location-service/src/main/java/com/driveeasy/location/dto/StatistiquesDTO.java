package com.driveeasy.location.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Indicateurs globaux pour GET /locations/statistiques.
 */
public class StatistiquesDTO {

    private BigDecimal chiffreAffairesTotal;
    private long totalLocations;
    private long locationsTerminees;
    private long locationsEnCours;
    private long locationsReservees;
    private int totalVehicules;
    private long vehiculesLoues;
    private double tauxOccupationPourcent;
    private List<TopVehiculeDTO> topVehicules;

    public BigDecimal getChiffreAffairesTotal() {
        return chiffreAffairesTotal;
    }

    public void setChiffreAffairesTotal(BigDecimal chiffreAffairesTotal) {
        this.chiffreAffairesTotal = chiffreAffairesTotal;
    }

    public long getTotalLocations() {
        return totalLocations;
    }

    public void setTotalLocations(long totalLocations) {
        this.totalLocations = totalLocations;
    }

    public long getLocationsTerminees() {
        return locationsTerminees;
    }

    public void setLocationsTerminees(long locationsTerminees) {
        this.locationsTerminees = locationsTerminees;
    }

    public long getLocationsEnCours() {
        return locationsEnCours;
    }

    public void setLocationsEnCours(long locationsEnCours) {
        this.locationsEnCours = locationsEnCours;
    }

    public long getLocationsReservees() {
        return locationsReservees;
    }

    public void setLocationsReservees(long locationsReservees) {
        this.locationsReservees = locationsReservees;
    }

    public int getTotalVehicules() {
        return totalVehicules;
    }

    public void setTotalVehicules(int totalVehicules) {
        this.totalVehicules = totalVehicules;
    }

    public long getVehiculesLoues() {
        return vehiculesLoues;
    }

    public void setVehiculesLoues(long vehiculesLoues) {
        this.vehiculesLoues = vehiculesLoues;
    }

    public double getTauxOccupationPourcent() {
        return tauxOccupationPourcent;
    }

    public void setTauxOccupationPourcent(double tauxOccupationPourcent) {
        this.tauxOccupationPourcent = tauxOccupationPourcent;
    }

    public List<TopVehiculeDTO> getTopVehicules() {
        return topVehicules;
    }

    public void setTopVehicules(List<TopVehiculeDTO> topVehicules) {
        this.topVehicules = topVehicules;
    }
}
