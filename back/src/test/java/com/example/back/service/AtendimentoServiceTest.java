package com.example.back.service;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.enums.StatusInternacao;
import com.example.back.exceptions.AtendimentoIndisponivelException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Cirurgiao;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.MedicoEspecialista;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);
    private static final LocalTime HORARIO = LocalTime.of(9, 0);
    private static final String SALA = "Sala 1";
    private static final Clock AGORA = Clock.fixed(Instant.parse("2026-12-06T13:00:00Z"), ZoneOffset.UTC);

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private InternacaoRepository internacaoRepository;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private ProfissionalService profissionalService;

    private AtendimentoService atendimentoService;

    private Paciente paciente;
    private MedicoClinicoGeral clinicoGeral;
    private MedicoEspecialista cardiologista;
    private Cirurgiao cirurgiaoCardiaco;

    @BeforeEach
    void preparar() {
        atendimentoService = new AtendimentoService(atendimentoRepository, internacaoRepository,
                pacienteService, profissionalService, AGORA);

        paciente = new Paciente();
        paciente.setId(1L);

        clinicoGeral = new MedicoClinicoGeral("Ana", "CRM-1", "3199999-0001", "ana@medcore.com");
        clinicoGeral.setId(1L);

        cardiologista = new MedicoEspecialista("Bruno", "CRM-2", "3199999-0002",
                "bruno@medcore.com", "Cardiologia");
        cardiologista.setId(2L);

        cirurgiaoCardiaco = new Cirurgiao("Carla", "CRM-3", "3199999-0003",
                "carla@medcore.com", "Cardíaca");
        cirurgiaoCardiaco.setId(3L);
    }

    private void prepararBusca(Profissional profissional) {
        when(pacienteService.buscarPorId(paciente.getId())).thenReturn(paciente);
        when(profissionalService.buscarPorId(profissional.getId())).thenReturn(profissional);
    }

    private void prepararPersistencia() {
        when(atendimentoRepository.save(any(Atendimento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void existentes(Atendimento... atendimentos) {
        when(atendimentoRepository.findByDataBetween(any(), any())).thenReturn(List.of(atendimentos));
    }

    private ProcedimentoCirurgico novoProcedimentoDe(Paciente outro) {
        return new ProcedimentoCirurgico(DATA, HORARIO, outro, cirurgiaoCardiaco, null, "Ponte de safena",
                "Cardíaca", null, "Sala 3");
    }

    private ConsultaRotina novaConsultaRotina() {
        return new ConsultaRotina(DATA, HORARIO, paciente, clinicoGeral, null, "Check-up");
    }

    private ConsultaEspecializada novaConsultaEspecializada(String especialidade) {
        return new ConsultaEspecializada(DATA, HORARIO, paciente, cardiologista,
                null, "Dor no peito", especialidade);
    }

    private ProcedimentoCirurgico novoProcedimento(String tipoCirurgia, String sala) {
        return new ProcedimentoCirurgico(DATA, HORARIO, paciente, cirurgiaoCardiaco,
                null, "Ponte de safena", tipoCirurgia, "Jejum de 8 horas", sala);
    }

    @Test
    void deveAgendarAtendimentoSemConflitos() {
        ConsultaRotina consulta = novaConsultaRotina();
        prepararBusca(clinicoGeral);
        prepararPersistencia();

        Atendimento resultado = atendimentoService.salvar(consulta);

        assertSame(paciente, resultado.getPaciente());
        assertSame(clinicoGeral, resultado.getProfissionalResponsavel());
        verify(atendimentoRepository).save(consulta);
    }

    @Test
    void deveImpedirDoisAtendimentosDoMesmoProfissionalNoMesmoHorario() {
        prepararBusca(clinicoGeral);
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(new ConsultaRotina(DATA, HORARIO, outro, clinicoGeral, null, "Retorno"));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtendimentoQueComecaDuranteOutroDoMesmoProfissional() {
        prepararBusca(clinicoGeral);
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(new ConsultaRotina(DATA, HORARIO.minusMinutes(20), outro, clinicoGeral, null, "Retorno"));

        AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));

        assertTrue(erro.getMessage().contains("08:40 às 09:10"));
    }

    @Test
    void devePermitirAtendimentoLogoAposOTerminoDoAnterior() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(new ConsultaRotina(DATA, HORARIO.minusMinutes(30), outro, clinicoGeral, null, "Retorno"));

        assertDoesNotThrow(() -> atendimentoService.salvar(novaConsultaRotina()));
    }

    @Test
    void deveIgnorarAtendimentosCanceladosNaVerificacaoDeAgenda() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();
        ConsultaRotina cancelada = new ConsultaRotina(DATA, HORARIO, paciente, clinicoGeral, null, "Retorno");
        cancelada.cancelar();
        existentes(cancelada);

        assertDoesNotThrow(() -> atendimentoService.salvar(novaConsultaRotina()));
    }

    @Test
    void deveImpedirAtendimentosSimultaneosDoMesmoPaciente() {
        prepararBusca(clinicoGeral);
        existentes(new ConsultaEspecializada(DATA, HORARIO.minusMinutes(30), paciente, cardiologista, null,
                "Dor no peito", "Cardiologia"));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveAgendarProcedimentoComSalaCirurgicaLivre() {
        ProcedimentoCirurgico procedimento = novoProcedimento("Cardíaca", SALA);
        prepararBusca(cirurgiaoCardiaco);
        prepararPersistencia();
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(new ProcedimentoCirurgico(DATA, HORARIO.plusHours(2), outro, cirurgiaoCardiaco, null,
                "Troca de válvula", "Cardíaca", null, SALA));

        atendimentoService.salvar(procedimento);

        verify(atendimentoRepository).save(procedimento);
    }

    @Test
    void deveImpedirConflitoDeReservaDeSalaCirurgica() {
        prepararBusca(cirurgiaoCardiaco);
        Cirurgiao outroCirurgiao = new Cirurgiao("Davi", "CRM-4", "3199999-0004", "davi@medcore.com", "Cardíaca");
        outroCirurgiao.setId(4L);
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(new ProcedimentoCirurgico(DATA, HORARIO.minusHours(1), outro, outroCirurgiao, null,
                "Troca de válvula", "Cardíaca", null, " sala 1 "));

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novoProcedimento("Cardíaca", SALA)));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveRespeitarDuracaoEstimadaDaCirurgia() {
        prepararBusca(cirurgiaoCardiaco);
        prepararPersistencia();
        Paciente outro = new Paciente();
        outro.setId(2L);
        ProcedimentoCirurgico curta = new ProcedimentoCirurgico(DATA, HORARIO.minusHours(1), outro,
                new Cirurgiao("Davi", "CRM-4", "3", "d@x.com", "Cardíaca"), null, "Biópsia", "Cardíaca", null, SALA);
        curta.getProfissionalResponsavel().setId(4L);
        curta.setDuracaoEstimadaMinutos(60);
        existentes(curta);

        assertDoesNotThrow(() -> atendimentoService.salvar(novoProcedimento("Cardíaca", SALA)));
    }

    @Test
    void deveExigirSalaCirurgicaParaProcedimento() {
        prepararBusca(cirurgiaoCardiaco);

        assertThrows(DadosInvalidosException.class,
                () -> atendimentoService.salvar(novoProcedimento("Cardíaca", " ")));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void consultaNaoConflitaComCirurgiaEmOutraSalaDeOutroPaciente() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();
        Paciente outro = new Paciente();
        outro.setId(2L);
        existentes(novoProcedimentoDe(outro));

        assertDoesNotThrow(() -> atendimentoService.salvar(novaConsultaRotina()));
    }

    @Test
    void deveRecusarAgendamentoNoPassado() {
        prepararBusca(clinicoGeral);
        ConsultaRotina consulta = new ConsultaRotina(LocalDate.of(2026, 12, 5), HORARIO, paciente,
                clinicoGeral, null, "Check-up");

        assertThrows(DadosInvalidosException.class, () -> atendimentoService.salvar(consulta));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void emergenciaDeveSerRegistradaNoDiaAtual() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();
        AtendimentoEmergencia hoje = new AtendimentoEmergencia(LocalDate.of(2026, 12, 6), LocalTime.of(8, 0),
                paciente, clinicoGeral, null, PrioridadeAtendimento.ALTA);
        AtendimentoEmergencia amanha = new AtendimentoEmergencia(DATA, HORARIO, paciente, clinicoGeral, null,
                PrioridadeAtendimento.ALTA);

        assertDoesNotThrow(() -> atendimentoService.salvar(hoje));
        assertThrows(DadosInvalidosException.class, () -> atendimentoService.salvar(amanha));
    }

    @Test
    void emergenciasNaoBloqueiamAgendaDoPlantonista() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();
        Paciente outro = new Paciente();
        outro.setId(2L);
        LocalDate hoje = LocalDate.of(2026, 12, 6);
        existentes(new AtendimentoEmergencia(hoje, LocalTime.of(14, 0), outro, clinicoGeral, null,
                PrioridadeAtendimento.CRITICA));

        assertDoesNotThrow(() -> atendimentoService.salvar(new AtendimentoEmergencia(hoje, LocalTime.of(14, 5),
                paciente, clinicoGeral, null, PrioridadeAtendimento.BAIXA)));
    }

    @Test
    void deveImpedirConsultaAmbulatorialDePacienteInternado() {
        prepararBusca(clinicoGeral);
        when(internacaoRepository.existsByPaciente_IdAndStatus(paciente.getId(), StatusInternacao.ATIVA))
                .thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void devePermitirCirurgiaDePacienteInternado() {
        prepararBusca(cirurgiaoCardiaco);
        prepararPersistencia();

        assertDoesNotThrow(() -> atendimentoService.salvar(novoProcedimento("Cardíaca", SALA)));
        verifyNoInteractions(internacaoRepository);
    }

    @Test
    void deveAgendarConsultaEspecializadaComEspecialidadeCompativel() {
        ConsultaEspecializada consulta = novaConsultaEspecializada("cardiologia");
        prepararBusca(cardiologista);
        prepararPersistencia();

        atendimentoService.salvar(consulta);

        verify(atendimentoRepository).save(consulta);
    }

    @Test
    void deveImpedirConsultaComEspecialidadeIncompativel() {
        prepararBusca(cardiologista);

        assertThrows(ProfissionalIncompativelException.class,
                () -> atendimentoService.salvar(novaConsultaEspecializada("Ortopedia")));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveImpedirProfissionalIncompativelComTipoDeAtendimento() {
        ConsultaRotina consulta = new ConsultaRotina(DATA, HORARIO, paciente,
                cardiologista, null, "Check-up");
        prepararBusca(cardiologista);

        assertThrows(ProfissionalIncompativelException.class,
                () -> atendimentoService.salvar(consulta));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveImpedirCirurgiaoNaoHabilitadoParaOTipoDeCirurgia() {
        prepararBusca(cirurgiaoCardiaco);

        assertThrows(ProfissionalIncompativelException.class,
                () -> atendimentoService.salvar(novoProcedimento("Neurológica", SALA)));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveImpedirProcedimentoCirurgicoComProfissionalNaoCirurgiao() {
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico(DATA, HORARIO, paciente,
                clinicoGeral, null, "Apendicectomia", "Geral", null, SALA);
        prepararBusca(clinicoGeral);

        assertThrows(ProfissionalIncompativelException.class,
                () -> atendimentoService.salvar(procedimento));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveExigirPacienteNoAtendimento() {
        ConsultaRotina consulta = new ConsultaRotina(DATA, HORARIO, null, clinicoGeral, null, "Check-up");

        assertThrows(DadosInvalidosException.class, () -> atendimentoService.salvar(consulta));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveExigirProfissionalNoAtendimento() {
        ConsultaRotina consulta = new ConsultaRotina(DATA, HORARIO, paciente, null, null, "Check-up");

        assertThrows(DadosInvalidosException.class, () -> atendimentoService.salvar(consulta));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveCancelarSemExcluirOAtendimento() {
        ConsultaRotina consulta = novaConsultaRotina();
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));
        prepararPersistencia();

        Atendimento resultado = atendimentoService.cancelar(10L);

        assertEquals("CANCELADA", resultado.situacaoNome());
        verify(atendimentoRepository, never()).delete(any());
    }

    @Test
    void deveConcluirAtendimentoComObservacoes() {
        ConsultaRotina consulta = novaConsultaRotina();
        consulta.iniciar();
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));
        prepararPersistencia();

        atendimentoService.executarAcao(10L, AcaoAtendimento.CONCLUIR, "Retorno em 30 dias.");

        assertEquals(StatusConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Retorno em 30 dias.", consulta.getObservacoes());
    }

    @Test
    void naoDevePersistirTransicaoInvalida() {
        ConsultaRotina consulta = novaConsultaRotina();
        consulta.cancelar();
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));

        assertThrows(TransicaoInvalidaException.class,
                () -> atendimentoService.executarAcao(10L, AcaoAtendimento.INICIAR, null));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveTraduzirStatusDaConsultaEmAcao() {
        ConsultaRotina consulta = novaConsultaRotina();
        when(atendimentoRepository.findById(10L)).thenReturn(Optional.of(consulta));
        prepararPersistencia();

        atendimentoService.atualizarStatusConsulta(10L, StatusConsulta.NAO_COMPARECEU);

        assertEquals(StatusConsulta.NAO_COMPARECEU, consulta.getSituacao());
        assertThrows(TransicaoInvalidaException.class,
                () -> atendimentoService.atualizarStatusConsulta(10L, StatusConsulta.AGENDADA));
    }

    @Test
    void deveRecusarStatusDeConsultaParaEmergencia() {
        AtendimentoEmergencia emergencia = new AtendimentoEmergencia(DATA, HORARIO, paciente, clinicoGeral,
                null, PrioridadeAtendimento.ALTA);
        when(atendimentoRepository.findById(11L)).thenReturn(Optional.of(emergencia));

        assertThrows(DadosInvalidosException.class,
                () -> atendimentoService.atualizarStatusConsulta(11L, StatusConsulta.CONFIRMADA));
    }

    @Test
    void deveEncaminharConsultaDeRotinaParaEspecialista() {
        ConsultaRotina origem = novaConsultaRotina();
        origem.setId(20L);
        origem.iniciar();
        when(atendimentoRepository.findById(20L)).thenReturn(Optional.of(origem));
        when(profissionalService.buscarPorId(cardiologista.getId())).thenReturn(cardiologista);
        when(pacienteService.buscarPorId(paciente.getId())).thenReturn(paciente);
        prepararPersistencia();

        ConsultaEspecializada encaminhamento = atendimentoService.encaminhar(20L, cardiologista.getId(),
                DATA.plusDays(1), HORARIO, "Cardiologia", "Avaliar sopro cardíaco");

        assertSame(origem, encaminhamento.getConsultaOrigem());
        assertEquals(20L, encaminhamento.getConsultaOrigemId());
        assertSame(paciente, encaminhamento.getPaciente());
        assertEquals(StatusConsulta.AGENDADA, encaminhamento.getSituacao());
    }

    @Test
    void naoDeveEncaminharConsultaQueAindaNaoComecou() {
        ConsultaRotina origem = novaConsultaRotina();
        when(atendimentoRepository.findById(20L)).thenReturn(Optional.of(origem));
        when(profissionalService.buscarPorId(cardiologista.getId())).thenReturn(cardiologista);

        assertThrows(TransicaoInvalidaException.class, () -> atendimentoService.encaminhar(20L,
                cardiologista.getId(), DATA.plusDays(1), HORARIO, "Cardiologia", "Avaliar sopro"));
        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void somenteConsultaDeRotinaPodeGerarEncaminhamento() {
        when(atendimentoRepository.findById(21L)).thenReturn(Optional.of(novaConsultaEspecializada("Cardiologia")));

        assertThrows(DadosInvalidosException.class, () -> atendimentoService.encaminhar(21L,
                cardiologista.getId(), DATA.plusDays(1), HORARIO, "Cardiologia", "Avaliar"));
    }

    @Test
    void encaminhamentoDeveRespeitarEspecialidadeDoProfissional() {
        ConsultaRotina origem = novaConsultaRotina();
        origem.iniciar();
        when(atendimentoRepository.findById(20L)).thenReturn(Optional.of(origem));
        when(profissionalService.buscarPorId(cardiologista.getId())).thenReturn(cardiologista);
        when(pacienteService.buscarPorId(paciente.getId())).thenReturn(paciente);

        assertThrows(ProfissionalIncompativelException.class, () -> atendimentoService.encaminhar(20L,
                cardiologista.getId(), DATA.plusDays(1), HORARIO, "Neurologia", "Avaliar"));
    }
}
