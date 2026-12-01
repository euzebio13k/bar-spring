package com.pegasus.bar.model;

import lombok.Getter;

@Getter
public enum StatusComanda {
    
    ABERTA("Aberta", "badge-info"),
    PAGA("Paga", "badge-success"),
    CANCELADA("Cancelada", "badge-danger");

    private final String descricao;
    private final String badgeClass;

    StatusComanda(String descricao, String badgeClass) {
        this.descricao = descricao;
        this.badgeClass = badgeClass;
    }
}