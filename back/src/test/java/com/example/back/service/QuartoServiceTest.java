package com.example.back.service;

import com.example.back.enums.StatusQuarto;
import com.example.back.enums.TipoQuarto;
import com.example.back.exceptions.CapacidadeInsuficienteException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.QuartoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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

    @Test
    void naoDeveSalvarQuartoSemCapacidade() {
        Quarto quarto = new Quarto("101", "1", null, TipoQuarto.ENFERMARIA);

        assertThrows(DadosInvalidosException.class, () -> quartoService.salvar(quarto));
        verify(quartoRepository, never()).save(any());
    }

    @Test
    void naoDeveSalvarQuartoComCapacidadeZeroOuNegativa() {
        assertThrows(DadosInvalidosException.class,
                () -> quartoService.salvar(new Quarto("101", "1", 0, TipoQuarto.UTI)));
        assertThrows(DadosInvalidosException.class,
                () -> quartoService.salvar(new Quarto("102", "1", -2, TipoQuarto.UTI)));
        verify(quartoRepository, never()).save(any());
    }

    @Test
    void deveSalvarQuartoComCapacidadeValida() {
        Quarto quarto = new Quarto("101", "1", 1, TipoQuarto.UTI);
        when(quartoRepository.save(quarto)).thenReturn(quarto);

        assertEquals(quarto, quartoService.salvar(quarto));
    }

    @Test
    void naoDeveAtualizarQuartoParaCapacidadeInvalida() {
        Quarto dados = new Quarto("101", "1", 0, TipoQuarto.UTI);
        when(quartoRepository.findById(1L)).thenReturn(Optional.of(new Quarto("101", "1", 1, TipoQuarto.UTI)));

        assertThrows(DadosInvalidosException.class, () -> quartoService.atualizar(1L, dados));
        verify(quartoRepository, never()).save(any());
    }

    @Test
    void naoDeveReduzirCapacidadeAbaixoDaOcupacao() {
        Quarto existente = new Quarto("101", "1", 3, TipoQuarto.ENFERMARIA);
        existente.adicionarPaciente();
        existente.adicionarPaciente();
        when(quartoRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThrows(CapacidadeInsuficienteException.class,
                () -> quartoService.atualizar(1L, new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA)));
        verify(quartoRepository, never()).save(any());
    }

    @Test
    void devePermitirReduzirCapacidadeAteAOcupacao() {
        Quarto existente = new Quarto("101", "1", 3, TipoQuarto.ENFERMARIA);
        existente.adicionarPaciente();
        when(quartoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(quartoRepository.save(existente)).thenReturn(existente);

        Quarto resultado = quartoService.atualizar(1L, new Quarto("101-A", "2", 1, TipoQuarto.APARTAMENTO));

        assertEquals("101-A", resultado.getNumero());
        assertEquals(1, resultado.getCapacidadeMaxima());
        assertEquals(StatusQuarto.OCUPADO, resultado.getSituacao());
    }

    @Test
    void deveRespeitarLimiteDeLeitosDoTipoDeQuarto() {
        assertThrows(DadosInvalidosException.class,
                () -> quartoService.salvar(new Quarto("301", "3", 2, TipoQuarto.UTI)));
        assertThrows(DadosInvalidosException.class,
                () -> quartoService.salvar(new Quarto("302", "3", 7, TipoQuarto.ENFERMARIA)));
        verify(quartoRepository, never()).save(any());
    }

    @Test
    void deveOcuparELiberarLeito() {
        Quarto quarto = new Quarto("101", "1", 2, TipoQuarto.ENFERMARIA);
        when(quartoRepository.findById(1L)).thenReturn(Optional.of(quarto));
        when(quartoRepository.save(quarto)).thenReturn(quarto);

        quartoService.ocuparLeito(1L);
        assertEquals(1, quarto.getOcupacaoAtual());

        quartoService.liberarLeito(1L);
        assertEquals(0, quarto.getOcupacaoAtual());
        verify(quartoRepository, times(2)).save(quarto);
    }
}
