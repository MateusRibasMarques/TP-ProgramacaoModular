package com.example.back.exceptions;

public class CapacidadeInsuficienteException extends RegraNegocioException {

    public CapacidadeInsuficienteException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
