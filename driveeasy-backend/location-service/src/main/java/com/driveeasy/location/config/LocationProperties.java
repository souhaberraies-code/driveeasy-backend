package com.driveeasy.location.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Propriétés métier externalisées dans config-repo/location-service.yml.
 */
@ConfigurationProperties(prefix = "driveeasy.location")
public class LocationProperties {

    private BigDecimal remiseFidele = new BigDecimal("0.05");
    private BigDecimal remiseVip = new BigDecimal("0.10");
    private BigDecimal coefficientPenalite = new BigDecimal("1.5");
    private int seuilFidele = 5;
    private int seuilVip = 15;
    private Map<String, BigDecimal> coefficientsCategorie = new HashMap<>();

    public BigDecimal getRemiseFidele() {
        return remiseFidele;
    }

    public void setRemiseFidele(BigDecimal remiseFidele) {
        this.remiseFidele = remiseFidele;
    }

    public BigDecimal getRemiseVip() {
        return remiseVip;
    }

    public void setRemiseVip(BigDecimal remiseVip) {
        this.remiseVip = remiseVip;
    }

    public BigDecimal getCoefficientPenalite() {
        return coefficientPenalite;
    }

    public void setCoefficientPenalite(BigDecimal coefficientPenalite) {
        this.coefficientPenalite = coefficientPenalite;
    }

    public int getSeuilFidele() {
        return seuilFidele;
    }

    public void setSeuilFidele(int seuilFidele) {
        this.seuilFidele = seuilFidele;
    }

    public int getSeuilVip() {
        return seuilVip;
    }

    public void setSeuilVip(int seuilVip) {
        this.seuilVip = seuilVip;
    }

    public Map<String, BigDecimal> getCoefficientsCategorie() {
        return coefficientsCategorie;
    }

    public void setCoefficientsCategorie(Map<String, BigDecimal> coefficientsCategorie) {
        this.coefficientsCategorie = coefficientsCategorie;
    }

    /**
     * Retourne le coefficient tarifaire associé à la catégorie du véhicule (1.0 par défaut).
     */
    public BigDecimal getCoefficientPourCategorie(String categorie) {
        if (categorie == null) {
            return BigDecimal.ONE;
        }
        return coefficientsCategorie.getOrDefault(categorie.toUpperCase(), BigDecimal.ONE);
    }
}
