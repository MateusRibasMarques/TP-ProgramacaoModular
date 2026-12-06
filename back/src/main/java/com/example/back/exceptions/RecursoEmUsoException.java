package com.example.back.exceptions;

public class RecursoEmUsoException extends RegraNegocioException {

    public RecursoEmUsoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
