package com.example.back.exceptions;

public class QuartoSemVagasException extends RegraNegocioException {

    public QuartoSemVagasException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
