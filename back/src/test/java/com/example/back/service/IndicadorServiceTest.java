package com.example.back.service;

import com.example.back.dto.AtendimentosPorProfissional;
import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.enums.StatusQuarto;
import com.example.back.enums.TipoQuarto;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.atendimento.*;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.Profissional;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.QuartoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IndicadorServiceTest {

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private QuartoRepository quartoRepository;

    @InjectMocks
    private IndicadorService service;

    private Paciente paciente;
    private Profissional ana;
    private Profissional bia;

    @BeforeEach
    void preparar() {
        paciente = new Paciente();
        paciente.setId(1L);
        ana = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        ana.setId(1L);
        bia = new MedicoClinicoGeral("Bia", "CRM-2", "2", "b@x.com");
        bia.setId(2L);
    }

    private ConsultaRotina consulta(LocalDate data, Profissional prof, StatusConsulta status) {
        ConsultaRotina c = new ConsultaRotina(data, LocalTime.of(8, 0), paciente, prof, null, "motivo");
        if (status == StatusConsulta.CONCLUIDA) {
            c.iniciar();
            c.concluir(null);
        } else if (status == StatusConsulta.CANCELADA) {
            c.cancelar();
        }
        return c;
    }

    private AtendimentoEmergencia emergencia(Profissional prof) {
        return new AtendimentoEmergencia(LocalDate.of(2026, 12, 5), LocalTime.of(8, 0), paciente, prof, null,
                PrioridadeAtendimento.ALTA);
    }

    @Test
    void deveContarApenasConsultasConcluidasDentroDoPeriodo() {
        when(atendimentoRepository.findAll()).thenReturn(List.of(
                consulta(LocalDate.of(2026, 12, 1), ana, StatusConsulta.CONCLUIDA),
                consulta(LocalDate.of(2026, 12, 31), ana, StatusConsulta.CONCLUIDA),
                consulta(LocalDate.of(2026, 12, 15), bia, StatusConsulta.CONCLUIDA),
                consulta(LocalDate.of(2026, 12, 15), bia, StatusConsulta.CANCELADA),
                consulta(LocalDate.of(2026, 11, 30), ana, StatusConsulta.CONCLUIDA),
                consulta(LocalDate.of(2027, 1, 1), ana, StatusConsulta.CONCLUIDA),
                emergencia(ana)));

        long total = service.consultasRealizadasNoPeriodo(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(3, total);
    }

    @Test
    void deveRetornarZeroQuandoNaoHaConsultasNoPeriodo() {
        when(atendimentoRepository.findAll()).thenReturn(List.of());

        assertEquals(0, service.consultasRealizadasNoPeriodo(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)));
    }

    @Test
    void deveRejeitarPeriodoInvalido() {
        assertThrows(DadosInvalidosException.class,
                () -> service.consultasRealizadasNoPeriodo(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
        assertThrows(DadosInvalidosException.class,
                () -> service.consultasRealizadasNoPeriodo(null, LocalDate.of(2026, 12, 1)));
    }

    @Test
    void deveContarAtendimentosPorModalidade() {
        ConsultaEspecializada especializada = new ConsultaEspecializada(LocalDate.of(2026, 12, 2),
                LocalTime.of(9, 0), paciente, ana, null, "m", "Cardiologia");
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico();
        when(atendimentoRepository.findAll()).thenReturn(List.of(
                consulta(LocalDate.of(2026, 12, 1), ana, StatusConsulta.AGENDADA),
                consulta(LocalDate.of(2026, 12, 2), ana, StatusConsulta.AGENDADA),
                especializada, emergencia(ana), cirurgia));

        Map<ModalidadeAtendimento, Long> resultado = service.atendimentosPorModalidade();

        assertEquals(2L, resultado.get(ModalidadeAtendimento.CONSULTA_ROTINA));
        assertEquals(1L, resultado.get(ModalidadeAtendimento.CONSULTA_ESPECIALIZADA));
        assertEquals(1L, resultado.get(ModalidadeAtendimento.EMERGENCIA));
        assertEquals(1L, resultado.get(ModalidadeAtendimento.CIRURGIA));
        assertEquals(4, resultado.size());
    }

    @Test
    void deveContarAtendimentosPorProfissional() {
        when(atendimentoRepository.findAll()).thenReturn(List.of(
                consulta(LocalDate.of(2026, 12, 1), ana, StatusConsulta.AGENDADA),
                consulta(LocalDate.of(2026, 12, 2), ana, StatusConsulta.AGENDADA),
                emergencia(ana),
                consulta(LocalDate.of(2026, 12, 3), bia, StatusConsulta.AGENDADA)));

        List<AtendimentosPorProfissional> resultado = service.atendimentosPorProfissional();

        assertEquals(List.of(new AtendimentosPorProfissional(1L, "Ana", 3),
                new AtendimentosPorProfissional(2L, "Bia", 1)), resultado);
    }

    @Test
    void deveSepararProfissionaisHomonimos() {
        Profissional outraAna = new MedicoClinicoGeral("Ana", "CRM-9", "9", "ana2@x.com");
        outraAna.setId(9L);
        when(atendimentoRepository.findAll()).thenReturn(List.of(
                consulta(LocalDate.of(2026, 12, 1), ana, StatusConsulta.AGENDADA),
                consulta(LocalDate.of(2026, 12, 2), outraAna, StatusConsulta.AGENDADA)));

        List<AtendimentosPorProfissional> resultado = service.atendimentosPorProfissional();

        assertEquals(2, resultado.size());
        assertEquals(List.of(1L, 9L), resultado.stream().map(AtendimentosPorProfissional::profissionalId).sorted().toList());
    }

    @Test
    void deveContarQuartosDisponiveisEOcupados() {
        Quarto lotado = new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA);
        lotado.adicionarPaciente();
        Quarto parcial = new Quarto("102", "1", 2, TipoQuarto.ENFERMARIA);
        parcial.adicionarPaciente();
        Quarto vazio = new Quarto("103", "1", 2, TipoQuarto.UTI);
        when(quartoRepository.findAll()).thenReturn(List.of(lotado, parcial, vazio));

        Map<StatusQuarto, Long> resultado = service.quartosDisponiveisEOcupados();

        assertEquals(2L, resultado.get(StatusQuarto.DISPONIVEL));
        assertEquals(1L, resultado.get(StatusQuarto.OCUPADO));
    }

    @Test
    void deveRetornarZerosQuandoNaoHaQuartos() {
        when(quartoRepository.findAll()).thenReturn(List.of());

        Map<StatusQuarto, Long> resultado = service.quartosDisponiveisEOcupados();

        assertEquals(0L, resultado.get(StatusQuarto.DISPONIVEL));
        assertEquals(0L, resultado.get(StatusQuarto.OCUPADO));
    }
}
