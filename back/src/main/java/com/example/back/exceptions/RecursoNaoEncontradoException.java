package com.example.back.exceptions;

public class RecursoNaoEncontradoException extends RegraNegocioException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.NAO_ENCONTRADO;
    }
}
