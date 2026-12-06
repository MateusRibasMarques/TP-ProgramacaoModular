package com.example.back.enums;

import com.example.back.util.MaquinaEstados;

import java.util.Set;

public enum StatusAtendimentoEmergencia {
    AGUARDANDO_AVALIACAO,
    EM_ATENDIMENTO,
    CONCLUIDO,
    CANCELADO;

    private static final MaquinaEstados<StatusAtendimentoEmergencia> MAQUINA =
            new MaquinaEstados<>(StatusAtendimentoEmergencia.class)
                    .permitir(AGUARDANDO_AVALIACAO, AcaoAtendimento.INICIAR, EM_ATENDIMENTO)
                    .permitir(AGUARDANDO_AVALIACAO, AcaoAtendimento.CANCELAR, CANCELADO)
                    .permitir(EM_ATENDIMENTO, AcaoAtendimento.CONCLUIR, CONCLUIDO);

    public StatusAtendimentoEmergencia aplicar(AcaoAtendimento acao) {
        return MAQUINA.aplicar(this, acao);
    }

    public Set<AcaoAtendimento> acoesPermitidas() {
        return MAQUINA.acoesPermitidas(this);
    }

    public boolean ocupaAgenda() {
        return this != CANCELADO;
    }
}
