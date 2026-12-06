package com.example.back.model.atendimento;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Entity
public abstract class Consulta extends Atendimento {

    @NotBlank(message = "Informe o motivo da consulta.")
    private String motivo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Enumerated(EnumType.STRING)
    private StatusConsulta situacao = StatusConsulta.AGENDADA;

    public Consulta() {
    }

    public Consulta(LocalDate data, LocalTime horario, Paciente paciente,
                    Profissional profissionalResponsavel, String observacoes,
                    String motivo) {
        super(data, horario, paciente, profissionalResponsavel, observacoes);
        this.motivo = motivo;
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
        return situacao.ocupaAgenda();
    }

    @Override
    protected void mudarSituacao(AcaoAtendimento acao) {
        situacao = situacao.aplicar(acao);
    }

    @Override
    public boolean permitidoDuranteInternacao() {
        return false;
    }

    public void confirmar() {
        executar(AcaoAtendimento.CONFIRMAR, null);
    }

    public void registrarAusencia() {
        executar(AcaoAtendimento.REGISTRAR_AUSENCIA, null);
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public StatusConsulta getSituacao() {
        return situacao;
    }
}