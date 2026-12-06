package com.example.back.service;

import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.util.Filtros;
import com.example.back.util.Operacoes;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;

@Service
public class AtendimentoConsultaService {

    private final AtendimentoRepository atendimentoRepository;

    public AtendimentoConsultaService(AtendimentoRepository atendimentoRepository) {
        this.atendimentoRepository = atendimentoRepository;
    }

    public List<Atendimento> filtrar(Predicate<Atendimento> criterio) {
        return Operacoes.filtrar(atendimentoRepository.findAll(), criterio);
    }

    public List<Atendimento> filtrar(Long pacienteId, Long profissionalId, String situacao) {
        Predicate<Atendimento> criterio = a -> true;
        if (pacienteId != null) {
            criterio = criterio.and(Filtros.porPaciente(pacienteId));
        }
        if (profissionalId != null) {
            criterio = criterio.and(Filtros.porProfissional(profissionalId));
        }
        if (situacao != null && !situacao.isBlank()) {
            criterio = criterio.and(Filtros.porSituacao(situacao));
        }
        return filtrar(criterio);
    }

    public List<Atendimento> listarPorPaciente(Long pacienteId) {
        return filtrar(Filtros.porPaciente(pacienteId));
    }

    public List<Atendimento> listarConsultasPorProfissional(Long profissionalId) {
        return filtrar(Filtros.somenteConsultas().and(Filtros.porProfissional(profissionalId)));
    }

    public List<Atendimento> listarPorSituacao(String situacao) {
        return filtrar(Filtros.porSituacao(situacao));
    }

    public List<AtendimentoEmergencia> listarEmergenciasPorPrioridade() {
        List<AtendimentoEmergencia> emergencias = Operacoes
                .filtrar(atendimentoRepository.findAll(), a -> a instanceof AtendimentoEmergencia)
                .stream().map(a -> (AtendimentoEmergencia) a).toList();
        return Operacoes.filtrarOrdenando(emergencias, e -> true, Filtros.prioridadeEmergencia());
    }
}
