package com.example.back.enums;

import com.example.back.exceptions.DadosInvalidosException;

import java.util.Arrays;

public enum AcaoAtendimento {
    CONFIRMAR("confirmar", "Confirmar"),
    INICIAR("iniciar", "Iniciar"),
    CONCLUIR("concluir", "Concluir"),
    CANCELAR("cancelar", "Cancelar"),
    REGISTRAR_AUSENCIA("nao-compareceu", "Registrar ausência");

    private final String caminho;
    private final String rotulo;

    AcaoAtendimento(String caminho, String rotulo) {
        this.caminho = caminho;
        this.rotulo = rotulo;
    }

    public String getCaminho() {
        return caminho;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static AcaoAtendimento porCaminho(String caminho) {
        return Arrays.stream(values())
                .filter(acao -> acao.caminho.equalsIgnoreCase(caminho))
                .findFirst()
                .orElseThrow(() -> new DadosInvalidosException("Ação de atendimento desconhecida: " + caminho + "."));
    }
}
