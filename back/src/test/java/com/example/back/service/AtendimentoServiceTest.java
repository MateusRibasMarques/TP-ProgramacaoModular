package com.example.back.service;

import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.AtendimentoIndisponivelException;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Cirurgiao;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.MedicoEspecialista;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.ProcedimentoCirurgicoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);
    private static final LocalTime HORARIO = LocalTime.of(9, 0);
    private static final String SALA = "Sala 1";

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private ProfissionalService profissionalService;

    @InjectMocks
    private AtendimentoService atendimentoService;

    private Paciente paciente;
    private MedicoClinicoGeral clinicoGeral;
    private MedicoEspecialista cardiologista;
    private Cirurgiao cirurgiaoCardiaco;

    @BeforeEach
    void preparar() {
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
        when(atendimentoRepository.existsByProfissionalResponsavelIdAndDataAndHorario(
                clinicoGeral.getId(), DATA, HORARIO)).thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtendimentosSimultaneosDoMesmoPaciente() {
        prepararBusca(clinicoGeral);
        when(atendimentoRepository.existsByPacienteIdAndDataAndHorario(
                paciente.getId(), DATA, HORARIO)).thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novaConsultaRotina()));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveAgendarProcedimentoComSalaCirurgicaLivre() {
        ProcedimentoCirurgico procedimento = novoProcedimento("Cardíaca", SALA);
        prepararBusca(cirurgiaoCardiaco);
        prepararPersistencia();

        atendimentoService.salvar(procedimento);

        verify(procedimentoCirurgicoRepository)
                .existsBySalaCirurgicaAndDataAndHorario(SALA, DATA, HORARIO);
        verify(atendimentoRepository).save(procedimento);
    }

    @Test
    void deveImpedirConflitoDeReservaDeSalaCirurgica() {
        prepararBusca(cirurgiaoCardiaco);
        when(procedimentoCirurgicoRepository.existsBySalaCirurgicaAndDataAndHorario(
                SALA, DATA, HORARIO)).thenReturn(true);

        assertThrows(AtendimentoIndisponivelException.class,
                () -> atendimentoService.salvar(novoProcedimento("Cardíaca", SALA)));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void deveExigirSalaCirurgicaParaProcedimento() {
        prepararBusca(cirurgiaoCardiaco);

        assertThrows(DadosInvalidosException.class,
                () -> atendimentoService.salvar(novoProcedimento("Cardíaca", " ")));

        verify(atendimentoRepository, never()).save(any());
    }

    @Test
    void naoDeveVerificarSalaCirurgicaParaConsulta() {
        prepararBusca(clinicoGeral);
        prepararPersistencia();

        atendimentoService.salvar(novaConsultaRotina());

        verifyNoInteractions(procedimentoCirurgicoRepository);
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
}
