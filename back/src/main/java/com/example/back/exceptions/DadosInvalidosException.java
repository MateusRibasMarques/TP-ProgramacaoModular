package com.example.back.exceptions;

public class DadosInvalidosException extends RegraNegocioException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }

    @Override
    public TipoErro getTipo() {
        return TipoErro.DADOS_INVALIDOS;
    }
}
