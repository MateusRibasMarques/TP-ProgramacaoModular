package com.example.back.util;

import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.model.atendimento.Consulta;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.quarto.Quarto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.function.Predicate;

public final class Filtros {

    private Filtros() {
    }

    public static Predicate<Atendimento> porPaciente(Long pacienteId) {
        return a -> a.getPaciente() != null && pacienteId.equals(a.getPaciente().getId());
    }

    public static Predicate<Atendimento> porProfissional(Long profissionalId) {
        return a -> a.getProfissionalResponsavel() != null
                && profissionalId.equals(a.getProfissionalResponsavel().getId());
    }

    public static Predicate<Atendimento> porSituacao(String situacao) {
        return a -> a.situacaoNome().equalsIgnoreCase(situacao);
    }

    public static Predicate<Atendimento> somenteConsultas() {
        return a -> a instanceof Consulta;
    }

    public static Predicate<Atendimento> consultaRealizadaEntre(LocalDate inicio, LocalDate fim) {
        return a -> a instanceof Consulta c
                && c.getSituacao() == StatusConsulta.CONCLUIDA
                && c.getData() != null
                && !c.getData().isBefore(inicio)
                && !c.getData().isAfter(fim);
    }

    public static Predicate<Atendimento> conflitantesCom(Atendimento novo) {
        return a -> a.conflitaCom(novo);
    }

    public static Predicate<Atendimento> ocupaIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        return a -> a.ocupaAgenda() && a.getInicio() != null
                && a.getInicio().isBefore(fim) && inicio.isBefore(a.getFim());
    }

    public static Predicate<Atendimento> naSalaCirurgica(String sala) {
        return a -> a instanceof ProcedimentoCirurgico p && p.usaSala(sala);
    }

    public static Predicate<Quarto> quartoComVaga() {
        return Quarto::isDisponivel;
    }

    public static Comparator<AtendimentoEmergencia> prioridadeEmergencia() {
        return Comparator.comparing(AtendimentoEmergencia::getPrioridade,
                        Comparator.nullsLast(Comparator.comparingInt(PrioridadeAtendimento::getNivel).reversed()))
                .thenComparing(AtendimentoEmergencia::getData, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(AtendimentoEmergencia::getHorario, Comparator.nullsLast(Comparator.naturalOrder()));
    }
}
