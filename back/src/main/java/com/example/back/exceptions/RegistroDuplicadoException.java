package com.example.back.exceptions;

public class RegistroDuplicadoException extends RegraNegocioException {

    public RegistroDuplicadoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
