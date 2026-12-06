package com.example.back.controller;

import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.enums.StatusQuarto;
import com.example.back.service.IndicadorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/indicadores")
public class IndicadorController {

    private final IndicadorService indicadorService;

    public IndicadorController(IndicadorService indicadorService) {
        this.indicadorService = indicadorService;
    }

    @GetMapping("/consultas-realizadas")
    public Map<String, Object> consultasRealizadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return Map.of("inicio", inicio, "fim", fim,
                "quantidade", indicadorService.consultasRealizadasNoPeriodo(inicio, fim));
    }

    @GetMapping("/atendimentos-por-modalidade")
    public Map<ModalidadeAtendimento, Long> porModalidade() {
        return indicadorService.atendimentosPorModalidade();
    }

    @GetMapping("/atendimentos-por-profissional")
    public Map<String, Long> porProfissional() {
        return indicadorService.atendimentosPorProfissional();
    }

    @GetMapping("/quartos")
    public Map<StatusQuarto, Long> quartos() {
        return indicadorService.quartosDisponiveisEOcupados();
    }
}
