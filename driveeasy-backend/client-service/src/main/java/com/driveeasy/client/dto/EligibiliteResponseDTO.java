package com.driveeasy.client.dto;

import com.driveeasy.client.model.CategorieClient;

/**
 * Résultat du contrôle d'éligibilité d'un client (âge et validité du permis).
 */
public class EligibiliteResponseDTO {

    private Long clientId;
    private boolean eligible;
    private int age;
    private boolean permisValide;
    private CategorieClient categorieClient;
    private String motif;

    public EligibiliteResponseDTO() {
    }

    public EligibiliteResponseDTO(Long clientId, boolean eligible, int age, boolean permisValide,
                                  CategorieClient categorieClient, String motif) {
        this.clientId = clientId;
        this.eligible = eligible;
        this.age = age;
        this.permisValide = permisValide;
        this.categorieClient = categorieClient;
        this.motif = motif;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isPermisValide() {
        return permisValide;
    }

    public void setPermisValide(boolean permisValide) {
        this.permisValide = permisValide;
    }

    public CategorieClient getCategorieClient() {
        return categorieClient;
    }

    public void setCategorieClient(CategorieClient categorieClient) {
        this.categorieClient = categorieClient;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
