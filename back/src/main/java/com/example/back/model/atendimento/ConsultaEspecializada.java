package com.example.back.model.atendimento;

import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class ConsultaEspecializada extends Consulta {

    @NotBlank(message = "Informe a especialidade da consulta.")
    private String especialidade;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "consulta_origem_id")
    private ConsultaRotina consultaOrigem;

    @Override
    public ModalidadeAtendimento modalidade() {
        return ModalidadeAtendimento.CONSULTA_ESPECIALIZADA;
    }

    @Override
    public Duration duracaoPrevista() {
        return Duration.ofMinutes(45);
    }

    @Override
    public void validarProfissional(Profissional profissional) {
        if (!profissional.atendeEspecialidade(especialidade)) {
            throw new ProfissionalIncompativelException(
                    "O profissional não atende a especialidade " + especialidade + ".");
        }
    }

    public ConsultaEspecializada() {
    }

    public ConsultaEspecializada(LocalDate data, LocalTime horario, Paciente paciente,
                                 Profissional profissionalResponsavel, String observacoes,
                                 String motivo, String especialidade) {
        super(data, horario, paciente, profissionalResponsavel, observacoes, motivo);
        this.especialidade = especialidade;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Long getConsultaOrigemId() {
        return consultaOrigem == null ? null : consultaOrigem.getId();
    }

    public ConsultaRotina getConsultaOrigem() {
        return consultaOrigem;
    }

    void vincularOrigem(ConsultaRotina origem) {
        this.consultaOrigem = origem;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}