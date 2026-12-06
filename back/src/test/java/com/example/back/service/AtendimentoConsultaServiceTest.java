package com.example.back.service;

import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.model.atendimento.*;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.util.Filtros;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtendimentoConsultaServiceTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @InjectMocks
    private AtendimentoConsultaService service;

    private Paciente paciente1;
    private Paciente paciente2;
    private Profissional profissional1;
    private Profissional profissional2;

    private ConsultaRotina consultaP1Prof1;
    private ConsultaRotina consultaP2Prof2Concluida;
    private AtendimentoEmergencia emergenciaAlta;
    private AtendimentoEmergencia emergenciaCritica;
    private AtendimentoEmergencia emergenciaBaixa;
    private AtendimentoEmergencia emergenciaAltaMaisTarde;

    @BeforeEach
    void preparar() {
        paciente1 = new Paciente();
        paciente1.setId(1L);
        paciente2 = new Paciente();
        paciente2.setId(2L);
        profissional1 = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        profissional1.setId(1L);
        profissional2 = new MedicoClinicoGeral("Bia", "CRM-2", "2", "b@x.com");
        profissional2.setId(2L);

        consultaP1Prof1 = new ConsultaRotina(DATA, LocalTime.of(8, 0), paciente1, profissional1, null, "Check-up");
        consultaP2Prof2Concluida = new ConsultaRotina(DATA, LocalTime.of(9, 0), paciente2, profissional2, null,
                "Retorno");
        consultaP2Prof2Concluida.setSituacao(StatusConsulta.CONCLUIDA);

        emergenciaAlta = emergencia(paciente1, PrioridadeAtendimento.ALTA, LocalTime.of(10, 0));
        emergenciaCritica = emergencia(paciente2, PrioridadeAtendimento.CRITICA, LocalTime.of(11, 0));
        emergenciaBaixa = emergencia(paciente1, PrioridadeAtendimento.BAIXA, LocalTime.of(7, 0));
        emergenciaAltaMaisTarde = emergencia(paciente2, PrioridadeAtendimento.ALTA, LocalTime.of(12, 0));
    }

    private AtendimentoEmergencia emergencia(Paciente paciente, PrioridadeAtendimento prioridade, LocalTime hora) {
        return new AtendimentoEmergencia(DATA, hora, paciente, profissional1, null, prioridade);
    }

    private void repositorioComTudo() {
        when(atendimentoRepository.findAll()).thenReturn(List.of(consultaP1Prof1, consultaP2Prof2Concluida,
                emergenciaAlta, emergenciaCritica, emergenciaBaixa, emergenciaAltaMaisTarde));
    }

    @Test
    void deveListarAtendimentosDeUmPaciente() {
        repositorioComTudo();

        List<Atendimento> resultado = service.listarPorPaciente(1L);

        assertEquals(List.of(consultaP1Prof1, emergenciaAlta, emergenciaBaixa), resultado);
    }

    @Test
    void deveRetornarListaVaziaParaPacienteSemAtendimentos() {
        repositorioComTudo();

        assertTrue(service.listarPorPaciente(99L).isEmpty());
    }

    @Test
    void deveFiltrarConsultasPorProfissionalIgnorandoOutrasModalidades() {
        repositorioComTudo();

        List<Atendimento> resultado = service.listarConsultasPorProfissional(1L);

        assertEquals(List.of(consultaP1Prof1), resultado);
    }

    @Test
    void deveFiltrarAtendimentosPorSituacaoIgnorandoCaixa() {
        repositorioComTudo();

        List<Atendimento> resultado = service.listarPorSituacao("concluida");

        assertEquals(List.of(consultaP2Prof2Concluida), resultado);
    }

    @Test
    void deveFiltrarEmergenciasPorSituacaoPropria() {
        repositorioComTudo();

        List<Atendimento> resultado = service.listarPorSituacao("AGUARDANDO_AVALIACAO");

        assertEquals(4, resultado.size());
        assertTrue(resultado.stream().allMatch(a -> a instanceof AtendimentoEmergencia));
    }

    @Test
    void deveCombinarCriteriosDeFiltro() {
        repositorioComTudo();

        List<Atendimento> resultado = service.filtrar(1L, 1L, "AGENDADA");

        assertEquals(List.of(consultaP1Prof1), resultado);
    }

    @Test
    void semCriteriosDeveRetornarTodosOsAtendimentos() {
        repositorioComTudo();

        assertEquals(6, service.filtrar(null, null, null).size());
    }

    @Test
    void deveAceitarPredicateArbitrario() {
        repositorioComTudo();

        List<Atendimento> resultado = service.filtrar(a -> a.getHorario().isBefore(LocalTime.of(8, 30)));

        assertEquals(List.of(consultaP1Prof1, emergenciaBaixa), resultado);
    }

    @Test
    void deveOrdenarEmergenciasPorPrioridadeEDepoisPorChegada() {
        repositorioComTudo();

        List<AtendimentoEmergencia> resultado = service.listarEmergenciasPorPrioridade();

        assertEquals(List.of(emergenciaCritica, emergenciaAlta, emergenciaAltaMaisTarde, emergenciaBaixa),
                resultado);
    }

    @Test
    void comparatorDeEmergenciaDeveColocarCriticaAntesDeBaixa() {
        assertTrue(Filtros.prioridadeEmergencia().compare(emergenciaCritica, emergenciaBaixa) < 0);
        assertTrue(Filtros.prioridadeEmergencia().compare(emergenciaBaixa, emergenciaCritica) > 0);
    }
}
