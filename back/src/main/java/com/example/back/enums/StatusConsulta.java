package com.example.back.enums;

import com.example.back.util.MaquinaEstados;

import java.util.Set;

public enum StatusConsulta {
    AGENDADA,
    CONFIRMADA,
    EM_ATENDIMENTO,
    CONCLUIDA,
    CANCELADA,
    NAO_COMPARECEU;

    private static final MaquinaEstados<StatusConsulta> MAQUINA = new MaquinaEstados<>(StatusConsulta.class)
            .permitir(AGENDADA, AcaoAtendimento.CONFIRMAR, CONFIRMADA)
            .permitir(AGENDADA, AcaoAtendimento.INICIAR, EM_ATENDIMENTO)
            .permitir(AGENDADA, AcaoAtendimento.CANCELAR, CANCELADA)
            .permitir(AGENDADA, AcaoAtendimento.REGISTRAR_AUSENCIA, NAO_COMPARECEU)
            .permitir(CONFIRMADA, AcaoAtendimento.INICIAR, EM_ATENDIMENTO)
            .permitir(CONFIRMADA, AcaoAtendimento.CANCELAR, CANCELADA)
            .permitir(CONFIRMADA, AcaoAtendimento.REGISTRAR_AUSENCIA, NAO_COMPARECEU)
            .permitir(EM_ATENDIMENTO, AcaoAtendimento.CONCLUIR, CONCLUIDA);

    public StatusConsulta aplicar(AcaoAtendimento acao) {
        return MAQUINA.aplicar(this, acao);
    }

    public Set<AcaoAtendimento> acoesPermitidas() {
        return MAQUINA.acoesPermitidas(this);
    }

    public boolean isFinal() {
        return MAQUINA.isFinal(this);
    }

    public boolean ocupaAgenda() {
        return this != CANCELADA && this != NAO_COMPARECEU;
    }
}
