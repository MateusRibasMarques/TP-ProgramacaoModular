package com.example.back.service;

import com.example.back.enums.StatusInternacao;
import com.example.back.enums.TipoQuarto;
import com.example.back.event.AltaRegistradaEvent;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.PacienteJaInternadoException;
import com.example.back.exceptions.QuartoSemVagasException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.internacao.Internacao;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.Profissional;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.InternacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternacaoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 6);
    private static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-06T13:00:00Z"), ZoneOffset.UTC);

    @Mock
    private InternacaoRepository internacaoRepository;

    @Mock
    private QuartoService quartoService;

    @Mock
    private PacienteService pacienteService;

    @Mock
    private ProfissionalService profissionalService;

    @Mock
    private ApplicationEventPublisher eventos;

    private InternacaoService internacaoService;

    private Internacao internacao;
    private Quarto quarto;
    private Paciente paciente;
    private Profissional profissional;

    @BeforeEach
    void preparar() {
        internacaoService = new InternacaoService(internacaoRepository, quartoService, pacienteService,
                profissionalService, eventos, RELOGIO);

        quarto = new Quarto("101", "1", 1, TipoQuarto.ENFERMARIA);
        quarto.setId(1L);
        paciente = new Paciente();
        paciente.setId(1L);
        profissional = new MedicoClinicoGeral("Ana", "CRM-1", "1", "a@x.com");
        profissional.setId(1L);

        internacao = new Internacao(paciente, profissional, quarto, HOJE.minusDays(1), HOJE.plusDays(3),
                "Observação clínica");
    }

    private void prepararBuscas() {
        when(pacienteService.buscarPorId(1L)).thenReturn(paciente);
        when(profissionalService.buscarPorId(1L)).thenReturn(profissional);
    }

    private Internacao internacaoAtivaComId() {
        quarto.adicionarPaciente();
        internacao.setId(1L);
        when(internacaoRepository.findById(1L)).thenReturn(Optional.of(internacao));
        return internacao;
    }

    @Test
    void deveRegistrarInternacaoOcupandoUmLeito() {
        prepararBuscas();
        when(quartoService.ocuparLeito(1L)).thenAnswer(i -> {
            quarto.adicionarPaciente();
            return quarto;
        });
        when(internacaoRepository.save(any(Internacao.class))).thenAnswer(i -> i.getArgument(0));

        Internacao resultado = internacaoService.registrarInternacao(internacao);

        assertEquals(StatusInternacao.ATIVA, resultado.getStatus());
        assertEquals(1, quarto.getOcupacaoAtual());
        verify(internacaoRepository).save(internacao);
    }

    @Test
    void deveImpedirInternacaoSimultanea() {
        prepararBuscas();
        when(internacaoRepository.existsByPaciente_IdAndStatus(1L, StatusInternacao.ATIVA)).thenReturn(true);

        assertThrows(PacienteJaInternadoException.class, () -> internacaoService.registrarInternacao(internacao));

        verify(quartoService, never()).ocuparLeito(any());
        verify(internacaoRepository, never()).save(any());
    }

    @Test
    void deveImpedirInternacaoEmQuartoLotado() {
        prepararBuscas();
        when(quartoService.ocuparLeito(1L)).thenThrow(new QuartoSemVagasException("Quarto lotado."));

        assertThrows(QuartoSemVagasException.class, () -> internacaoService.registrarInternacao(internacao));
        verify(internacaoRepository, never()).save(any());
    }

    @Test
    void deveImpedirDataDeEntradaFutura() {
        internacao.setDataEntrada(HOJE.plusDays(1));
        internacao.setDataPrevistaAlta(HOJE.plusDays(5));

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarInternacao(internacao));
        verifyNoInteractions(quartoService);
    }

    @Test
    void deveImpedirPrevisaoDeAltaAnteriorAEntrada() {
        internacao.setDataEntrada(HOJE);
        internacao.setDataPrevistaAlta(HOJE.minusDays(2));

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarInternacao(internacao));
        verifyNoInteractions(quartoService);
        verify(internacaoRepository, never()).save(any());
    }

    @Test
    void deveExigirQuartoNaInternacao() {
        internacao.setQuarto(null);

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarInternacao(internacao));
        verify(internacaoRepository, never()).save(any());
    }

    @Test
    void deveExigirPacienteNaInternacao() {
        internacao.setPaciente(null);

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarInternacao(internacao));
        verify(internacaoRepository, never()).save(any());
    }

    @Test
    void deveRegistrarAltaEPublicarEvento() {
        internacaoAtivaComId();
        when(internacaoRepository.save(any(Internacao.class))).thenAnswer(i -> i.getArgument(0));

        Internacao resultado = internacaoService.registrarAlta(1L, HOJE);

        assertEquals(StatusInternacao.ALTA_REGISTRADA, resultado.getStatus());
        assertEquals(HOJE, resultado.getDataEfetivaAlta());
        verify(eventos).publishEvent(new AltaRegistradaEvent(1L, 1L, 1L, HOJE));
    }

    @Test
    void deveImpedirAltaDuplicada() {
        internacaoAtivaComId();
        internacao.registrarAlta(HOJE, HOJE);

        assertThrows(TransicaoInvalidaException.class, () -> internacaoService.registrarAlta(1L, HOJE));
        verify(internacaoRepository, never()).save(any());
        verifyNoInteractions(eventos);
    }

    @Test
    void deveImpedirAltaAnteriorAEntrada() {
        internacaoAtivaComId();

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarAlta(1L, HOJE.minusDays(5)));
        assertTrue(internacao.isAtiva());
        verifyNoInteractions(eventos);
    }

    @Test
    void deveImpedirAltaFutura() {
        internacaoAtivaComId();

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarAlta(1L, HOJE.plusDays(1)));
        verifyNoInteractions(eventos);
    }

    @Test
    void deveExigirDataDaAlta() {
        internacaoAtivaComId();

        assertThrows(DadosInvalidosException.class, () -> internacaoService.registrarAlta(1L, null));
        verify(internacaoRepository, never()).save(any());
    }
}
