package com.example.back.service;

import com.example.back.dto.AtendimentosPorProfissional;
import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.enums.StatusQuarto;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.QuartoRepository;
import com.example.back.util.Filtros;
import com.example.back.util.Operacoes;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IndicadorService {

    private final AtendimentoRepository atendimentoRepository;
    private final QuartoRepository quartoRepository;

    public IndicadorService(AtendimentoRepository atendimentoRepository, QuartoRepository quartoRepository) {
        this.atendimentoRepository = atendimentoRepository;
        this.quartoRepository = quartoRepository;
    }

    public long consultasRealizadasNoPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new DadosInvalidosException("Período inválido: informe início e fim, com fim >= início.");
        }
        return Operacoes.contar(atendimentoRepository.findAll(), Filtros.consultaRealizadaEntre(inicio, fim));
    }

    public Map<ModalidadeAtendimento, Long> atendimentosPorModalidade() {
        Map<ModalidadeAtendimento, Long> resultado = new EnumMap<>(ModalidadeAtendimento.class);
        for (ModalidadeAtendimento m : ModalidadeAtendimento.values()) {
            resultado.put(m, 0L);
        }
        resultado.putAll(Operacoes.contarPor(atendimentoRepository.findAll(), Atendimento::modalidade));
        return resultado;
    }

    public List<AtendimentosPorProfissional> atendimentosPorProfissional() {
        List<Atendimento> atendimentos = atendimentoRepository.findAll();
        Map<Long, String> nomes = new HashMap<>();
        atendimentos.forEach(a -> nomes.putIfAbsent(a.getProfissionalResponsavel().getId(),
                a.getProfissionalResponsavel().getNome()));
        return Operacoes.contarPor(atendimentos, a -> a.getProfissionalResponsavel().getId())
                .entrySet().stream()
                .map(e -> new AtendimentosPorProfissional(e.getKey(), nomes.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(AtendimentosPorProfissional::quantidade).reversed()
                        .thenComparing(AtendimentosPorProfissional::nome))
                .toList();
    }

    public Map<StatusQuarto, Long> quartosDisponiveisEOcupados() {
        Map<StatusQuarto, Long> resultado = new EnumMap<>(StatusQuarto.class);
        for (StatusQuarto s : StatusQuarto.values()) {
            resultado.put(s, 0L);
        }
        resultado.putAll(Operacoes.contarPor(quartoRepository.findAll(), Quarto::getSituacao));
        return resultado;
    }
}
