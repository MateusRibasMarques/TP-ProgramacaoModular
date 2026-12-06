package com.example.back.exceptions;

public enum TipoErro {
    DADOS_INVALIDOS(400),
    NAO_ENCONTRADO(404),
    CONFLITO(409),
    REGRA_VIOLADA(422);

    private final int codigoHttp;

    TipoErro(int codigoHttp) {
        this.codigoHttp = codigoHttp;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }
}
