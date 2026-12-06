package com.example.back.exceptions;

public class PacienteJaInternadoException extends RegraNegocioException {

    public PacienteJaInternadoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
