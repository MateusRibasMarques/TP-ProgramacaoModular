package com.example.back.service;

import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.RegistroDuplicadoException;
import com.example.back.model.paciente.Paciente;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @Mock
    private InternacaoRepository internacaoRepository;

    @InjectMocks
    private PacienteService service;

    private Paciente novoPaciente(String cpf) {
        return new Paciente("Ana Souza", cpf, LocalDate.of(1990, 5, 10), "(31) 99999-0000",
                "Rua A, 1", "ana@x.com");
    }

    @Test
    void deveCadastrarPacienteIgnorandoIdInformado() {
        Paciente paciente = novoPaciente("123.456.789-00");
        paciente.setId(7L);
        when(pacienteRepository.save(paciente)).thenReturn(paciente);

        service.salvar(paciente);

        assertNull(paciente.getId());
    }

    @Test
    void deveImpedirCpfDuplicadoNoCadastro() {
        when(pacienteRepository.existsByCpf("123.456.789-00")).thenReturn(true);

        assertThrows(RegistroDuplicadoException.class, () -> service.salvar(novoPaciente("123.456.789-00")));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void deveImpedirCpfDeOutroPacienteNaEdicao() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(novoPaciente("111.111.111-11")));
        when(pacienteRepository.existsByCpfAndIdNot("222.222.222-22", 1L)).thenReturn(true);

        assertThrows(RegistroDuplicadoException.class, () -> service.atualizar(1L, novoPaciente("222.222.222-22")));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void deveImpedirExclusaoDePacienteComHistorico() {
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(novoPaciente("111.111.111-11")));
        when(atendimentoRepository.existsByPacienteId(1L)).thenReturn(true);

        assertThrows(RecursoEmUsoException.class, () -> service.excluir(1L));
        verify(pacienteRepository, never()).delete(any());
    }

    @Test
    void deveExcluirPacienteSemHistorico() {
        Paciente paciente = novoPaciente("111.111.111-11");
        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));

        service.excluir(1L);

        verify(pacienteRepository).delete(paciente);
    }

    @Test
    void deveInformarPacienteInexistente() {
        when(pacienteRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(9L));
    }
}
