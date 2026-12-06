package com.example.back.enums;

import com.example.back.exceptions.DadosInvalidosException;

public enum TipoQuarto {
    ENFERMARIA("Enfermaria", 6),
    APARTAMENTO("Apartamento", 2),
    UTI("UTI", 1);

    private final String descricao;
    private final int capacidadeLimite;

    TipoQuarto(String descricao, int capacidadeLimite) {
        this.descricao = descricao;
        this.capacidadeLimite = capacidadeLimite;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getCapacidadeLimite() {
        return capacidadeLimite;
    }

    public void validarCapacidade(int capacidade) {
        if (capacidade > capacidadeLimite) {
            throw new DadosInvalidosException("Quartos do tipo " + descricao + " comportam no máximo "
                    + capacidadeLimite + (capacidadeLimite == 1 ? " leito." : " leitos."));
        }
    }
}
