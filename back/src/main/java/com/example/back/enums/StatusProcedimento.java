package com.example.back.enums;

import com.example.back.util.MaquinaEstados;

import java.util.Set;

public enum StatusProcedimento {
    AGENDADO,
    EM_ANDAMENTO,
    CONCLUIDO,
    CANCELADO;

    private static final MaquinaEstados<StatusProcedimento> MAQUINA = new MaquinaEstados<>(StatusProcedimento.class)
            .permitir(AGENDADO, AcaoAtendimento.INICIAR, EM_ANDAMENTO)
            .permitir(AGENDADO, AcaoAtendimento.CANCELAR, CANCELADO)
            .permitir(EM_ANDAMENTO, AcaoAtendimento.CONCLUIR, CONCLUIDO)
            .permitir(EM_ANDAMENTO, AcaoAtendimento.CANCELAR, CANCELADO);

    public StatusProcedimento aplicar(AcaoAtendimento acao) {
        return MAQUINA.aplicar(this, acao);
    }

    public Set<AcaoAtendimento> acoesPermitidas() {
        return MAQUINA.acoesPermitidas(this);
    }

    public boolean ocupaAgenda() {
        return this != CANCELADO;
    }
}
