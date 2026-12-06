package com.example.back.enums;

public enum ModalidadeAtendimento {
    CONSULTA_ROTINA("Consulta de rotina"),
    CONSULTA_ESPECIALIZADA("Consulta especializada"),
    EMERGENCIA("Emergência"),
    CIRURGIA("Cirurgia");

    private final String descricao;

    ModalidadeAtendimento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
