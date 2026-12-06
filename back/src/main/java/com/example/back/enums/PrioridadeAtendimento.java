package com.example.back.enums;

public enum PrioridadeAtendimento {
    BAIXA(1),
    MODERADA(2),
    ALTA(3),
    CRITICA(4);

    private final int nivel;

    PrioridadeAtendimento(int nivel) {
        this.nivel = nivel;
    }

    public int getNivel() {
        return nivel;
    }
}
