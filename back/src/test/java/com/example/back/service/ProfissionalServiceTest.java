package com.example.back.service;

import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.profissional.Cirurgiao;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.MedicoEspecialista;
import com.example.back.repository.ProfissionalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfissionalServiceTest {

    @Mock
    private ProfissionalRepository profissionalRepository;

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
}
