
package com.example.back.service;

import com.example.back.enums.StatusInternacao;
import com.example.back.event.AltaRegistradaEvent;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.PacienteJaInternadoException;
import com.example.back.model.internacao.Internacao;
import com.example.back.repository.InternacaoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class InternacaoService extends ServicoCrud<Internacao, Long> {

    private final InternacaoRepository internacaoRepository;
    private final QuartoService quartoService;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;
    private final ApplicationEventPublisher eventos;
    private final Clock relogio;

    public InternacaoService(InternacaoRepository internacaoRepository,
            QuartoService quartoService,
            PacienteService pacienteService,
            ProfissionalService profissionalService,
            ApplicationEventPublisher eventos,
            Clock relogio) {
        super(internacaoRepository, "Internação não encontrada.");
        this.internacaoRepository = internacaoRepository;
        this.quartoService = quartoService;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
        this.eventos = eventos;
        this.relogio = relogio;
    }

    public List<Internacao> listarAtivas() {
        return internacaoRepository.findByStatus(StatusInternacao.ATIVA);
    }

    @Transactional
    public Internacao registrarInternacao(Internacao internacao) {
        if (internacao.getPaciente() == null || internacao.getPaciente().getId() == null) {
            throw new DadosInvalidosException("A internação deve estar associada a um paciente.");
        }
        if (internacao.getProfissionalResponsavel() == null
                || internacao.getProfissionalResponsavel().getId() == null) {
            throw new DadosInvalidosException("A internação deve estar associada a um profissional responsável.");
        }
        if (internacao.getQuarto() == null || internacao.getQuarto().getId() == null) {
            throw new DadosInvalidosException("A internação deve estar associada a um quarto.");
        }
        internacao.validarDatas(LocalDate.now(relogio));

        internacao.setId(null);
        internacao.setPaciente(pacienteService.buscarPorId(internacao.getPaciente().getId()));
        internacao.setProfissionalResponsavel(
                profissionalService.buscarPorId(internacao.getProfissionalResponsavel().getId()));

        if (internacaoRepository.existsByPaciente_IdAndStatus(internacao.getPaciente().getId(),
                StatusInternacao.ATIVA)) {
            throw new PacienteJaInternadoException("O paciente já possui uma internação ativa.");
        }

        internacao.setQuarto(quartoService.ocuparLeito(internacao.getQuarto().getId()));
        return internacaoRepository.save(internacao);
    }

    @Transactional
    public Internacao registrarAlta(Long id, LocalDate dataEfetivaAlta) {
        Internacao internacao = buscarPorId(id);
        internacao.registrarAlta(dataEfetivaAlta, LocalDate.now(relogio));
        Internacao salva = internacaoRepository.save(internacao);
        eventos.publishEvent(new AltaRegistradaEvent(salva.getId(), salva.getPaciente().getId(),
                salva.getQuarto().getId(), dataEfetivaAlta));
        return salva;
    }
}
