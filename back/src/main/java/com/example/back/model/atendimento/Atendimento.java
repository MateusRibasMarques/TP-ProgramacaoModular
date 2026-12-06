package com.example.back.model.atendimento;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipoAtendimento")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ConsultaRotina.class, name = "CONSULTA_ROTINA"),
        @JsonSubTypes.Type(value = ConsultaEspecializada.class, name = "CONSULTA_ESPECIALIZADA"),
        @JsonSubTypes.Type(value = AtendimentoEmergencia.class, name = "EMERGENCIA"),
        @JsonSubTypes.Type(value = ProcedimentoCirurgico.class, name = "CIRURGIA")
})
public abstract class Atendimento {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Informe a data do atendimento.")
    private LocalDate data;

    @NotNull(message = "Informe o horário do atendimento.")
    private LocalTime horario;

    private String observacoes;

    @NotNull(message = "Informe o paciente.")
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @NotNull(message = "Informe o profissional responsável.")
    @ManyToOne
    @JoinColumn(name = "profissional_id")
    private Profissional profissionalResponsavel;

    public Atendimento() {
    }

    public Atendimento(LocalDate data, LocalTime horario, Paciente paciente,
            Profissional profissionalResponsavel, String observacoes) {
        this.data = data;
        this.horario = horario;
        this.paciente = paciente;
        this.observacoes = observacoes;
        this.profissionalResponsavel = profissionalResponsavel;
    }

    public abstract ModalidadeAtendimento modalidade();

    public abstract void validarProfissional(Profissional profissional);

    public abstract String situacaoNome();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public abstract Set<AcaoAtendimento> getAcoesDisponiveis();

    public abstract boolean ocupaAgenda();

    public abstract Duration duracaoPrevista();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDateTime getInicio() {
        return data == null || horario == null ? null : LocalDateTime.of(data, horario);
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public LocalDateTime getFim() {
        LocalDateTime inicio = getInicio();
        return inicio == null ? null : inicio.plus(duracaoPrevista());
    }

    public boolean conflitaCom(Atendimento outro) {
        if (outro == this || (id != null && id.equals(outro.id))) {
            return false;
        }
        if (!ocupaAgenda() || !outro.ocupaAgenda() || getInicio() == null || outro.getInicio() == null) {
            return false;
        }
        return getInicio().isBefore(outro.getFim()) && outro.getInicio().isBefore(getFim());
    }

    public void validarDataAgendamento(LocalDateTime agora) {
        if (getInicio().isBefore(agora)) {
            throw new DadosInvalidosException("Não é possível agendar um atendimento em data ou horário que já passou.");
        }
    }

    public boolean permitidoDuranteInternacao() {
        return true;
    }

    protected abstract void mudarSituacao(AcaoAtendimento acao);

    public final void executar(AcaoAtendimento acao, String observacoes) {
        mudarSituacao(acao);
        if (acao == AcaoAtendimento.CONCLUIR) {
            registrarConclusao(observacoes);
        }
    }

    public final void iniciar() {
        executar(AcaoAtendimento.INICIAR, null);
    }

    public final void concluir(String observacoes) {
        executar(AcaoAtendimento.CONCLUIR, observacoes);
    }

    public final void cancelar() {
        executar(AcaoAtendimento.CANCELAR, null);
    }

    protected void registrarConclusao(String observacoes) {
        if (observacoes != null && !observacoes.isBlank()) {
            this.observacoes = observacoes.trim();
        }
    }

    public void registrarObservacoes(String observacoes) {
        if (observacoes == null || observacoes.isBlank()) {
            throw new DadosInvalidosException("Informe as observações do atendimento.");
        }
        this.observacoes = observacoes.trim();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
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
}