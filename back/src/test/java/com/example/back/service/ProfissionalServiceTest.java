package com.example.back.service;

import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.RecursoNaoEncontradoException;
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
import com.example.back.repository.ProcedimentoCirurgicoRepository;
import com.example.back.repository.ProfissionalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfissionalServiceTest {

    @Mock
    private ProfissionalRepository profissionalRepository;

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private InternacaoRepository internacaoRepository;

    @Mock
    private ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;

    @InjectMocks
    private ProfissionalService service;

    @Test
    void deveAtualizarDadosComunsEEspecialidade() {
        MedicoEspecialista existente = new MedicoEspecialista("Bruno", "CRM-2", "1", "b@x.com", "Cardiologia");
        existente.setId(2L);
        MedicoEspecialista dados = new MedicoEspecialista("Bruno Lima", "CRM-9", "2", "novo@x.com", "Neurologia");
        when(profissionalRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(profissionalRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        MedicoEspecialista resultado = (MedicoEspecialista) service.atualizar(2L, dados);

        assertEquals("Bruno Lima", resultado.getNome());
        assertEquals("CRM-9", resultado.getRegistroProfissional());
        assertEquals("Neurologia", resultado.getEspecialidade());
    }

    @Test
    void deveAtualizarAreaCirurgicaDoCirurgiao() {
        Cirurgiao existente = new Cirurgiao("Carla", "CRM-3", "1", "c@x.com", "Cardíaca");
        Cirurgiao dados = new Cirurgiao("Carla", "CRM-3", "1", "c@x.com", "Ortopédica");
        when(profissionalRepository.findById(3L)).thenReturn(Optional.of(existente));
        when(profissionalRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Cirurgiao resultado = (Cirurgiao) service.atualizar(3L, dados);

        assertEquals("Ortopédica", resultado.getAreaAtuacaoCirurgica());
    }

    @Test
    void deveImpedirTrocaDeTipoDoProfissional() {
        MedicoClinicoGeral existente = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        Cirurgiao dados = new Cirurgiao("Ana", "CRM-1", "1", "a@x.com", "Cardíaca");
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThrows(DadosInvalidosException.class, () -> service.atualizar(1L, dados));
        verify(profissionalRepository, never()).save(any());
    }

    @Test
    void deveFalharAoAtualizarProfissionalInexistente() {
        when(profissionalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.atualizar(99L, new MedicoClinicoGeral()));
    }

    @Test
    void deveListarApenasEspecialistasLivresNoHorario() {
        MedicoEspecialista bruno = new MedicoEspecialista("Bruno", "CRM-2", "1", "b@x.com", "Cardiologia");
        bruno.setId(2L);
        MedicoEspecialista bia = new MedicoEspecialista("Bia", "CRM-5", "1", "bia@x.com", "Cardiologia");
        bia.setId(5L);
        MedicoEspecialista neuro = new MedicoEspecialista("Nina", "CRM-6", "1", "n@x.com", "Neurologia");
        neuro.setId(6L);
        LocalDate dia = LocalDate.of(2026, 12, 10);
        when(profissionalRepository.findAll()).thenReturn(List.of(bruno, bia, neuro));
        when(atendimentoRepository.findByDataBetween(any(), any())).thenReturn(List.of(
                new ConsultaEspecializada(dia, LocalTime.of(9, 30), new Paciente(), bruno, null, "m", "Cardiologia")));

        List<Profissional> livres = service.listarDisponiveis("cardiologia", dia, LocalTime.of(9, 0), 45);

        assertEquals(List.of(bia), livres);
    }

    @Test
    void deveIgnorarAtendimentosCanceladosNaDisponibilidade() {
        MedicoClinicoGeral ana = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        ana.setId(1L);
        LocalDate dia = LocalDate.of(2026, 12, 10);
        ConsultaRotina cancelada = new ConsultaRotina(dia, LocalTime.of(9, 0), new Paciente(), ana, null, "m");
        cancelada.cancelar();
        when(profissionalRepository.findAll()).thenReturn(List.of(ana));
        when(atendimentoRepository.findByDataBetween(any(), any())).thenReturn(List.of(cancelada));

        assertEquals(List.of(ana), service.listarDisponiveis(null, dia, LocalTime.of(9, 0), null));
    }

    @Test
    void deveExigirDataEHorarioJuntosNaDisponibilidade() {
        assertThrows(DadosInvalidosException.class,
                () -> service.listarDisponiveis(null, LocalDate.of(2026, 12, 10), null, null));
    }

    @Test
    void deveListarProcedimentosDoCirurgiao() {
        Cirurgiao carla = new Cirurgiao("Carla", "CRM-3", "1", "c@x.com", "Cardíaca");
        carla.setId(3L);
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico();
        when(profissionalRepository.findById(3L)).thenReturn(Optional.of(carla));
        when(procedimentoCirurgicoRepository.findByProfissionalResponsavelIdOrderByDataAscHorarioAsc(3L))
                .thenReturn(List.of(procedimento));

        assertEquals(List.of(procedimento), service.listarProcedimentos(3L));
    }

    @Test
    void naoDeveListarProcedimentosDeQuemNaoEhCirurgiao() {
        MedicoClinicoGeral ana = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(ana));

        assertThrows(DadosInvalidosException.class, () -> service.listarProcedimentos(1L));
        verifyNoInteractions(procedimentoCirurgicoRepository);
    }
}
