package com.example.back.model.atendimento;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusAtendimentoEmergencia;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Entity
public class AtendimentoEmergencia extends Atendimento {

    @NotNull(message = "Informe a prioridade do atendimento de emergência.")
    @Enumerated(EnumType.STRING)
    private PrioridadeAtendimento prioridade;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Enumerated(EnumType.STRING)
    private StatusAtendimentoEmergencia situacao =
            StatusAtendimentoEmergencia.AGUARDANDO_AVALIACAO;

    public AtendimentoEmergencia() {
    }

    public AtendimentoEmergencia(LocalDate data, LocalTime horario,
                                 Paciente paciente,
                                 Profissional profissionalResponsavel,
                                 String observacoes,
                                 PrioridadeAtendimento prioridade) {
        super(data, horario, paciente, profissionalResponsavel, observacoes);
        this.prioridade = prioridade;
    }

    @Override
    public ModalidadeAtendimento modalidade() {
        return ModalidadeAtendimento.EMERGENCIA;
    }

    @Override
    public void validarProfissional(Profissional profissional) {
        if (!profissional.realizaAtendimentoClinico()) {
            throw new ProfissionalIncompativelException(
                    "O atendimento de emergência deve ser realizado por um médico clínico geral.");
        }
    }

    @Override
    public String situacaoNome() {
        return situacao.name();
    }

    @Override
    public Set<AcaoAtendimento> getAcoesDisponiveis() {
        return situacao.acoesPermitidas();
    }

    @Override
    public boolean ocupaAgenda() {
        return false;
    }

    @Override
    public Duration duracaoPrevista() {
        return Duration.ofMinutes(30);
    }

    @Override
    public void validarDataAgendamento(LocalDateTime agora) {
        if (!agora.toLocalDate().equals(getData())) {
            throw new DadosInvalidosException("O atendimento de emergência deve ser registrado com a data de hoje.");
        }
    }

    @Override
    protected void mudarSituacao(AcaoAtendimento acao) {
        situacao = situacao.aplicar(acao);
    }

    public PrioridadeAtendimento getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(PrioridadeAtendimento prioridade) {
        this.prioridade = prioridade;
    }

    public StatusAtendimentoEmergencia getSituacao() {
        return situacao;
    }
}
