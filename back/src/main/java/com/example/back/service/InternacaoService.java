
package com.example.back.service;

import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.PacienteJaInternadoException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.enums.StatusInternacao;
import com.example.back.model.internacao.Internacao;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.InternacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class InternacaoService {

    private final InternacaoRepository internacaoRepository;
    private final QuartoService quartoService;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;

    public InternacaoService(InternacaoRepository internacaoRepository,
            QuartoService quartoService,
            PacienteService pacienteService,
            ProfissionalService profissionalService) {
        this.internacaoRepository = internacaoRepository;
        this.quartoService = quartoService;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
    }

    public List<Internacao> listarTodas() {
        return internacaoRepository.findAll();
    }

    public Internacao buscarPorId(Long id) {
        return internacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Internação não encontrada."));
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
        if (internacao.getDataEntrada() != null && internacao.getDataPrevistaAlta() != null
                && internacao.getDataPrevistaAlta().isBefore(internacao.getDataEntrada())) {
            throw new DadosInvalidosException("A previsão de alta não pode ser anterior à data de entrada.");
        }

        internacao.setPaciente(pacienteService.buscarPorId(internacao.getPaciente().getId()));
        internacao.setProfissionalResponsavel(
                profissionalService.buscarPorId(internacao.getProfissionalResponsavel().getId()));

        boolean possuiInternacaoAtiva = internacaoRepository.existsByPaciente_IdAndStatus(
                internacao.getPaciente().getId(), StatusInternacao.ATIVA);

        if (possuiInternacaoAtiva) {
            throw new PacienteJaInternadoException("O paciente já possui uma internação ativa.");
        }

        Quarto quarto = quartoService.buscarPorId(internacao.getQuarto().getId());
        quarto.adicionarPaciente();
        quartoService.salvar(quarto);

        internacao.setQuarto(quarto);
        internacao.setStatus(StatusInternacao.ATIVA);

        return internacaoRepository.save(internacao);
    }

    @Transactional
    public Internacao registrarAlta(Long id, LocalDate dataEfetivaAlta) {
        Internacao internacao = buscarPorId(id);

        if (internacao.getStatus() == StatusInternacao.ALTA_REGISTRADA) {
            throw new TransicaoInvalidaException("Esta internação já possui alta registrada.");
        }

        if (dataEfetivaAlta == null) {
            throw new DadosInvalidosException("Informe a data da alta.");
        }
        if (internacao.getDataEntrada() != null && dataEfetivaAlta.isBefore(internacao.getDataEntrada())) {
            throw new DadosInvalidosException("A data da alta não pode ser anterior à data de entrada.");
        }

        internacao.setStatus(StatusInternacao.ALTA_REGISTRADA);
        internacao.setDataEfetivaAlta(dataEfetivaAlta);

        Quarto quarto = internacao.getQuarto();
        quarto.removerPaciente();
        quartoService.salvar(quarto);

        return internacaoRepository.save(internacao);
    }
}
