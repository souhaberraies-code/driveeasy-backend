package com.driveeasy.client.dto;

import com.driveeasy.client.model.CategorieClient;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pour la mise à jour de la catégorie de fidélité d'un client.
 */
public class CategorieUpdateDTO {

    @NotNull(message = "La catégorie client est obligatoire")
    private CategorieClient categorieClient;

    public CategorieClient getCategorieClient() {
        return categorieClient;
    }

    public void setCategorieClient(CategorieClient categorieClient) {
        this.categorieClient = categorieClient;
    }
}
