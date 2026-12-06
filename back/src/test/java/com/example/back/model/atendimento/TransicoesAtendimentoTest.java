package com.example.back.model.atendimento;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusAtendimentoEmergencia;
import com.example.back.enums.StatusConsulta;
import com.example.back.enums.StatusProcedimento;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.TransicaoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TransicoesAtendimentoTest {

    private ConsultaRotina novaConsulta() {
        return new ConsultaRotina(LocalDate.now().plusDays(1), LocalTime.of(9, 0), null, null, null, "Check-up");
    }

    private AtendimentoEmergencia novaEmergencia() {
        return new AtendimentoEmergencia(LocalDate.now(), LocalTime.of(9, 0), null, null, null,
                PrioridadeAtendimento.ALTA);
    }

    private ProcedimentoCirurgico novoProcedimento() {
        return new ProcedimentoCirurgico(LocalDate.now().plusDays(1), LocalTime.of(9, 0), null, null, null,
                "Apendicectomia", "Geral", null, "Sala 1");
    }

    @ParameterizedTest
    @CsvSource({
            "AGENDADA, CONFIRMAR, CONFIRMADA",
            "AGENDADA, INICIAR, EM_ATENDIMENTO",
            "AGENDADA, CANCELAR, CANCELADA",
            "AGENDADA, REGISTRAR_AUSENCIA, NAO_COMPARECEU",
            "CONFIRMADA, INICIAR, EM_ATENDIMENTO",
            "CONFIRMADA, CANCELAR, CANCELADA",
            "CONFIRMADA, REGISTRAR_AUSENCIA, NAO_COMPARECEU",
            "EM_ATENDIMENTO, CONCLUIR, CONCLUIDA"
    })
    void devePermitirTransicoesValidasDaConsulta(StatusConsulta origem, AcaoAtendimento acao,
            StatusConsulta destino) {
        assertEquals(destino, origem.aplicar(acao));
    }

    @ParameterizedTest
    @CsvSource({
            "AGENDADA, CONCLUIR",
            "CONFIRMADA, CONFIRMAR",
            "EM_ATENDIMENTO, CANCELAR",
            "EM_ATENDIMENTO, REGISTRAR_AUSENCIA",
            "CONCLUIDA, CANCELAR",
            "CANCELADA, INICIAR",
            "NAO_COMPARECEU, CONFIRMAR"
    })
    void deveRejeitarTransicoesInvalidasDaConsulta(StatusConsulta origem, AcaoAtendimento acao) {
        assertThrows(TransicaoInvalidaException.class, () -> origem.aplicar(acao));
    }

    @ParameterizedTest
    @EnumSource(value = StatusConsulta.class, names = {"CONCLUIDA", "CANCELADA", "NAO_COMPARECEU"})
    void situacoesFinaisNaoTemAcoes(StatusConsulta status) {
        assertTrue(status.isFinal());
        assertTrue(status.acoesPermitidas().isEmpty());
    }

    @Test
    void deveConcluirConsultaRegistrandoObservacoes() {
        ConsultaRotina consulta = novaConsulta();
        consulta.confirmar();
        consulta.iniciar();
        consulta.concluir("Paciente orientado a retornar em 30 dias.");

        assertEquals(StatusConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Paciente orientado a retornar em 30 dias.", consulta.getObservacoes());
        assertTrue(consulta.getAcoesDisponiveis().isEmpty());
    }

    @Test
    void consultaCanceladaOuAusenteNaoOcupaAgenda() {
        ConsultaRotina cancelada = novaConsulta();
        cancelada.cancelar();
        ConsultaRotina ausente = novaConsulta();
        ausente.registrarAusencia();

        assertFalse(cancelada.ocupaAgenda());
        assertFalse(ausente.ocupaAgenda());
        assertTrue(novaConsulta().ocupaAgenda());
    }

    @Test
    void deveListarAcoesDisponiveisDeUmaConsultaAgendada() {
        assertEquals(Set.of(AcaoAtendimento.CONFIRMAR, AcaoAtendimento.INICIAR, AcaoAtendimento.CANCELAR,
                AcaoAtendimento.REGISTRAR_AUSENCIA), novaConsulta().getAcoesDisponiveis());
    }

    @Test
    void deveConduzirEmergenciaAteAConclusao() {
        AtendimentoEmergencia emergencia = novaEmergencia();
        assertEquals(Set.of(AcaoAtendimento.INICIAR, AcaoAtendimento.CANCELAR), emergencia.getAcoesDisponiveis());

        emergencia.iniciar();
        assertEquals(StatusAtendimentoEmergencia.EM_ATENDIMENTO, emergencia.getSituacao());
        assertThrows(TransicaoInvalidaException.class, emergencia::cancelar);

        emergencia.concluir("Paciente medicado e liberado.");
        assertEquals(StatusAtendimentoEmergencia.CONCLUIDO, emergencia.getSituacao());
        assertEquals("Paciente medicado e liberado.", emergencia.getObservacoes());
    }

    @Test
    void emergenciaNaoPodeSerConfirmada() {
        AtendimentoEmergencia emergencia = novaEmergencia();

        assertThrows(TransicaoInvalidaException.class,
                () -> emergencia.executar(AcaoAtendimento.CONFIRMAR, null));
        assertThrows(TransicaoInvalidaException.class, () -> emergencia.concluir(null));
    }

    @Test
    void deveRegistrarHorariosReaisEObservacoesPosOperatorias() {
        ProcedimentoCirurgico procedimento = novoProcedimento();

        procedimento.iniciar();
        assertEquals(StatusProcedimento.EM_ANDAMENTO, procedimento.getSituacao());
        assertNotNull(procedimento.getDataHoraInicioReal());

        procedimento.concluir("Sem intercorrências.");
        assertEquals(StatusProcedimento.CONCLUIDO, procedimento.getSituacao());
        assertNotNull(procedimento.getDataHoraFimReal());
        assertEquals("Sem intercorrências.", procedimento.getObservacoesPosOperatorias());
    }

    @Test
    void procedimentoCanceladoNaoPodeSerIniciado() {
        ProcedimentoCirurgico procedimento = novoProcedimento();
        procedimento.cancelar();

        assertFalse(procedimento.ocupaAgenda());
        assertThrows(TransicaoInvalidaException.class, procedimento::iniciar);
        assertThrows(TransicaoInvalidaException.class, procedimento::cancelar);
    }

    @Test
    void deveExigirTextoAoRegistrarObservacoes() {
        ConsultaRotina consulta = novaConsulta();

        assertThrows(DadosInvalidosException.class, () -> consulta.registrarObservacoes("  "));
        consulta.registrarObservacoes(" Trazer exames. ");
        assertEquals("Trazer exames.", consulta.getObservacoes());
    }

    @Test
    void deveIdentificarAcaoPeloCaminho() {
        assertEquals(AcaoAtendimento.REGISTRAR_AUSENCIA, AcaoAtendimento.porCaminho("nao-compareceu"));
        assertThrows(DadosInvalidosException.class, () -> AcaoAtendimento.porCaminho("reabrir"));
    }
}
