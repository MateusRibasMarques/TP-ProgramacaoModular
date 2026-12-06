package com.example.back.exceptions;

public class AtendimentoIndisponivelException extends RegraNegocioException {

    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.CONFLITO;
    }
}
