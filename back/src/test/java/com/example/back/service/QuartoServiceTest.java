package com.example.back.service;

import com.example.back.enums.TipoQuarto;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.QuartoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuartoServiceTest {

    @Mock
    private QuartoRepository quartoRepository;

    @InjectMocks
    private QuartoService quartoService;

    @Test
    void deveListarApenasQuartosComVaga() {
        Quarto lotado = new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA);
        lotado.adicionarPaciente();
        Quarto comVaga = new Quarto("102", "1", 2, TipoQuarto.ENFERMARIA);
        comVaga.adicionarPaciente();
        Quarto vazio = new Quarto("103", "2", 1, TipoQuarto.UTI);
        when(quartoRepository.findAll()).thenReturn(List.of(lotado, comVaga, vazio));

        List<Quarto> resultado = quartoService.listarDisponiveis();

        assertEquals(List.of(comVaga, vazio), resultado);
    }

    @Test
    void deveRetornarVazioQuandoTodosEstaoLotados() {
        Quarto lotado = new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA);
        lotado.adicionarPaciente();
        when(quartoRepository.findAll()).thenReturn(List.of(lotado));

        assertTrue(quartoService.listarDisponiveis().isEmpty());
    }

    @Test
    void quartoVoltaAListaDeDisponiveisAposAlta() {
        Quarto quarto = new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA);
        quarto.adicionarPaciente();
        when(quartoRepository.findAll()).thenReturn(List.of(quarto));
        assertTrue(quartoService.listarDisponiveis().isEmpty());

        quarto.removerPaciente();

        assertEquals(List.of(quarto), quartoService.listarDisponiveis());
    }
}
