package com.example.back.exceptions;

public abstract class RegraNegocioException extends RuntimeException {

    protected RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    public abstract TipoErro getTipo();
}
