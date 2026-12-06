package com.example.back.model.atendimento;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.enums.StatusProcedimento;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.example.back.util.Textos;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Entity
public class ProcedimentoCirurgico extends Atendimento {

    public static final int DURACAO_PADRAO_MINUTOS = 120;

    @NotBlank(message = "Informe a descrição do procedimento.")
    private String descricao;

    @NotBlank(message = "Informe o tipo de cirurgia.")
    private String tipoCirurgia;

    @NotBlank(message = "Informe a sala cirúrgica.")
    private String salaCirurgica;

    @Min(value = 15, message = "A duração estimada da cirurgia deve ser de pelo menos 15 minutos.")
    @Max(value = 1440, message = "A duração estimada da cirurgia deve ser de no máximo 24 horas.")
    private Integer duracaoEstimadaMinutos;

    private String observacoesPreOperatorias;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String observacoesPosOperatorias;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dataHoraInicioReal;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime dataHoraFimReal;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Enumerated(EnumType.STRING)
    private StatusProcedimento situacao = StatusProcedimento.AGENDADO;

    public ProcedimentoCirurgico() {
    }

    public ProcedimentoCirurgico(LocalDate data, LocalTime horario, Paciente paciente,
                                 Profissional profissionalResponsavel, String observacoes,
                                 String descricao, String tipoCirurgia,
                                 String observacoesPreOperatorias, String salaCirurgica) {
        super(data, horario, paciente, profissionalResponsavel, observacoes);
        this.descricao = descricao;
        this.tipoCirurgia = tipoCirurgia;
        this.salaCirurgica = salaCirurgica;
        this.observacoesPreOperatorias = observacoesPreOperatorias;
    }

    @Override
    public ModalidadeAtendimento modalidade() {
        return ModalidadeAtendimento.CIRURGIA;
    }

    @Override
    public void validarProfissional(Profissional profissional) {
        if (!profissional.habilitadoParaCirurgia(tipoCirurgia)) {
            throw new ProfissionalIncompativelException(
                    "O profissional não é um cirurgião habilitado para cirurgia " + tipoCirurgia + ".");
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
        return situacao.ocupaAgenda();
    }

    @Override
    public Duration duracaoPrevista() {
        return Duration.ofMinutes(duracaoEstimadaMinutos == null ? DURACAO_PADRAO_MINUTOS : duracaoEstimadaMinutos);
    }

    public boolean usaSala(String sala) {
        return Textos.equivalentes(salaCirurgica, sala);
    }

    @Override
    protected void mudarSituacao(AcaoAtendimento acao) {
        situacao = situacao.aplicar(acao);
        if (acao == AcaoAtendimento.INICIAR) {
            dataHoraInicioReal = LocalDateTime.now();
        } else if (acao == AcaoAtendimento.CONCLUIR) {
            dataHoraFimReal = LocalDateTime.now();
        }
    }

    @Override
    protected void registrarConclusao(String observacoes) {
        if (observacoes != null && !observacoes.isBlank()) {
            this.observacoesPosOperatorias = observacoes.trim();
        }
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getTipoCirurgia() {
        return tipoCirurgia;
    }

    public void setTipoCirurgia(String tipoCirurgia) {
        this.tipoCirurgia = tipoCirurgia;
    }

    public String getSalaCirurgica() {
        return salaCirurgica;
    }

    public void setSalaCirurgica(String salaCirurgica) {
        this.salaCirurgica = salaCirurgica;
    }

    public Integer getDuracaoEstimadaMinutos() {
        return duracaoEstimadaMinutos;
    }

    public void setDuracaoEstimadaMinutos(Integer duracaoEstimadaMinutos) {
        this.duracaoEstimadaMinutos = duracaoEstimadaMinutos;
    }

    public String getObservacoesPreOperatorias() {
        return observacoesPreOperatorias;
    }

    public void setObservacoesPreOperatorias(String observacoesPreOperatorias) {
        this.observacoesPreOperatorias = observacoesPreOperatorias;
    }

    public String getObservacoesPosOperatorias() {
        return observacoesPosOperatorias;
    }

    public LocalDateTime getDataHoraInicioReal() {
        return dataHoraInicioReal;
    }

    public LocalDateTime getDataHoraFimReal() {
        return dataHoraFimReal;
    }

    public StatusProcedimento getSituacao() {
        return situacao;
    }
}