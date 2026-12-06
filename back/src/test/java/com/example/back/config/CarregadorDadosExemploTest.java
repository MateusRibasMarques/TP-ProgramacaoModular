package com.example.back.config;

import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.internacao.Internacao;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.PacienteRepository;
import com.example.back.repository.ProfissionalRepository;
import com.example.back.repository.QuartoRepository;
import com.example.back.service.AtendimentoService;
import com.example.back.service.InternacaoService;
import com.example.back.service.PacienteService;
import com.example.back.service.ProfissionalService;
import com.example.back.service.QuartoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarregadorDadosExemploTest {

    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private ProfissionalRepository profissionalRepository;
    @Mock
    private QuartoRepository quartoRepository;
    @Mock
    private PacienteService pacienteService;
    @Mock
    private ProfissionalService profissionalService;
    @Mock
    private QuartoService quartoService;
    @Mock
    private AtendimentoService atendimentoService;
    @Mock
    private AtendimentoRepository atendimentoRepository;
    @Mock
    private InternacaoService internacaoService;

    @InjectMocks
    private CarregadorDadosExemplo carregador;

    @Test
    void naoDeveCarregarQuandoJaExistemPacientes() {
        when(pacienteRepository.count()).thenReturn(3L);

        carregador.run();

        verifyNoInteractions(pacienteService, profissionalService, quartoService, atendimentoService,
                internacaoService);
    }

    @Test
    void naoDeveCarregarQuandoJaExistemQuartos() {
        when(pacienteRepository.count()).thenReturn(0L);
        when(profissionalRepository.count()).thenReturn(0L);
        when(quartoRepository.count()).thenReturn(1L);

        carregador.run();

        verifyNoInteractions(pacienteService, profissionalService, quartoService, atendimentoService,
                internacaoService);
    }

    @Test
    void deveCarregarOsDadosQuandoOBancoEstaVazio() {
        AtomicLong ids = new AtomicLong();
        when(pacienteRepository.count()).thenReturn(0L);
        when(profissionalRepository.count()).thenReturn(0L);
        when(quartoRepository.count()).thenReturn(0L);
        when(pacienteService.salvar(any(Paciente.class))).thenAnswer(i -> {
            Paciente p = i.getArgument(0);
            p.setId(ids.incrementAndGet());
            return p;
        });
        when(profissionalService.salvar(any(Profissional.class))).thenAnswer(i -> {
            Profissional p = i.getArgument(0);
            p.setId(ids.incrementAndGet());
            return p;
        });
        when(quartoService.salvar(any(Quarto.class))).thenAnswer(i -> {
            Quarto q = i.getArgument(0);
            q.setId(ids.incrementAndGet());
            return q;
        });
        when(atendimentoService.salvar(any(Atendimento.class))).thenAnswer(i -> {
            Atendimento a = i.getArgument(0);
            a.setId(ids.incrementAndGet());
            return a;
        });
        when(internacaoService.registrarInternacao(any(Internacao.class))).thenAnswer(i -> {
            Internacao in = i.getArgument(0);
            in.setId(ids.incrementAndGet());
            return in;
        });

        assertDoesNotThrow(() -> carregador.run());

        verify(pacienteService, times(5)).salvar(any(Paciente.class));
        verify(profissionalService, times(5)).salvar(any(Profissional.class));
        verify(quartoService, times(5)).salvar(any(Quarto.class));
        verify(atendimentoService, times(7)).salvar(any(Atendimento.class));
        verify(atendimentoRepository, times(2)).save(any(Atendimento.class));
        verify(internacaoService, times(3)).registrarInternacao(any(Internacao.class));
        verify(internacaoService, times(1)).registrarAlta(any(), any());
    }

    @Test
    void naoDeveDerrubarAAplicacaoSeOCarregamentoFalhar() {
        when(pacienteRepository.count()).thenReturn(0L);
        when(profissionalRepository.count()).thenReturn(0L);
        when(quartoRepository.count()).thenReturn(0L);
        when(pacienteService.salvar(any(Paciente.class))).thenThrow(new IllegalStateException("falha"));

        assertDoesNotThrow(() -> carregador.run());
    }
}
