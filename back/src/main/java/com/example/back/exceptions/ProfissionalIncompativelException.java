package com.example.back.exceptions;

public class ProfissionalIncompativelException extends RegraNegocioException {

    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.REGRA_VIOLADA;
    }
}
