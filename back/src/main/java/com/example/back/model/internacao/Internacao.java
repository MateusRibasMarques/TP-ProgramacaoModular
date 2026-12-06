package com.example.back.model.internacao;

import com.example.back.enums.StatusInternacao;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.example.back.model.quarto.Quarto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
public class Internacao {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Informe o paciente.")
    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @NotNull(message = "Informe o profissional responsável.")
    @ManyToOne
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissionalResponsavel;

    @NotNull(message = "Informe o quarto.")
    @ManyToOne
    @JoinColumn(name = "quarto_id", nullable = false)
    private Quarto quarto;

    @NotNull(message = "Informe a data de entrada.")
    private LocalDate dataEntrada;

    @NotNull(message = "Informe a data prevista de alta.")
    private LocalDate dataPrevistaAlta;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDate dataEfetivaAlta;

    private String observacoes;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Enumerated(EnumType.STRING)
    private StatusInternacao status = StatusInternacao.ATIVA;

    public Internacao() {
    }

    public Internacao(Paciente paciente, Profissional profissionalResponsavel, Quarto quarto, LocalDate dataEntrada, LocalDate dataPrevistaAlta, String observacoes) {
        this.paciente = paciente;
        this.profissionalResponsavel = profissionalResponsavel;
        this.quarto = quarto;
        this.dataEntrada = dataEntrada;
        this.dataPrevistaAlta = dataPrevistaAlta;
        this.observacoes = observacoes;
    }

    public boolean isAtiva() {
        return status == StatusInternacao.ATIVA;
    }

    public void validarDatas(LocalDate hoje) {
        if (dataEntrada == null || dataPrevistaAlta == null) {
            throw new DadosInvalidosException("Informe a data de entrada e a previsão de alta.");
        }
        if (dataEntrada.isAfter(hoje)) {
            throw new DadosInvalidosException("A data de entrada não pode ser futura.");
        }
        if (dataPrevistaAlta.isBefore(dataEntrada)) {
            throw new DadosInvalidosException("A previsão de alta não pode ser anterior à data de entrada.");
        }
    }

    public void registrarAlta(LocalDate dataAlta, LocalDate hoje) {
        if (!isAtiva()) {
            throw new TransicaoInvalidaException("Esta internação já possui alta registrada.");
        }
        if (dataAlta == null) {
            throw new DadosInvalidosException("Informe a data da alta.");
        }
        if (dataEntrada != null && dataAlta.isBefore(dataEntrada)) {
            throw new DadosInvalidosException("A data da alta não pode ser anterior à data de entrada.");
        }
        if (dataAlta.isAfter(hoje)) {
            throw new DadosInvalidosException("A data da alta não pode ser futura.");
        }
        this.status = StatusInternacao.ALTA_REGISTRADA;
        this.dataEfetivaAlta = dataAlta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Profissional getProfissionalResponsavel() {
        return profissionalResponsavel;
    }

    public void setProfissionalResponsavel(Profissional profissionalResponsavel) {
        this.profissionalResponsavel = profissionalResponsavel;
    }

    public Quarto getQuarto() {
        return quarto;
    }

    public void setQuarto(Quarto quarto) {
        this.quarto = quarto;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDate getDataPrevistaAlta() {
        return dataPrevistaAlta;
    }

    public void setDataPrevistaAlta(LocalDate dataPrevistaAlta) {
        this.dataPrevistaAlta = dataPrevistaAlta;
    }

    public LocalDate getDataEfetivaAlta() {
        return dataEfetivaAlta;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public StatusInternacao getStatus() {
        return status;
    }
}