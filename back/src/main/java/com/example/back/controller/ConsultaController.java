package com.example.back.controller;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.service.AtendimentoConsultaService;
import com.example.back.service.AtendimentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping({"/consultas", "/atendimentos"})
public class ConsultaController {

    private final AtendimentoService atendimentoService;
    private final AtendimentoConsultaService consultaService;

    public ConsultaController(AtendimentoService atendimentoService, AtendimentoConsultaService consultaService) {
        this.atendimentoService = atendimentoService;
        this.consultaService = consultaService;
    }

    @GetMapping
    public List<Atendimento> listarTodas(@RequestParam(required = false) Long pacienteId,
            @RequestParam(required = false) Long profissionalId,
            @RequestParam(required = false) String situacao) {
        return consultaService.filtrar(pacienteId, profissionalId, situacao);
    }

    @GetMapping("/paciente/{pacienteId}")
    public List<Atendimento> listarPorPaciente(@PathVariable Long pacienteId) {
        return consultaService.listarPorPaciente(pacienteId);
    }

    @GetMapping("/profissional/{profissionalId}")
    public List<Atendimento> listarConsultasPorProfissional(@PathVariable Long profissionalId) {
        return consultaService.listarConsultasPorProfissional(profissionalId);
    }

    @GetMapping("/emergencias/prioridade")
    public List<AtendimentoEmergencia> emergenciasPorPrioridade() {
        return consultaService.listarEmergenciasPorPrioridade();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Atendimento> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(atendimentoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Atendimento> agendarConsulta(@Valid @RequestBody Atendimento atendimento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atendimentoService.salvar(atendimento));
    }

    @PutMapping("/{id}/{acao:confirmar|iniciar|concluir|cancelar|nao-compareceu}")
    public ResponseEntity<Atendimento> executarAcao(@PathVariable Long id, @PathVariable String acao,
            @RequestBody(required = false) RegistroObservacoes corpo) {
        String observacoes = corpo == null ? null : corpo.observacoes();
        return ResponseEntity.ok(atendimentoService.executarAcao(id, AcaoAtendimento.porCaminho(acao), observacoes));
    }

    @PostMapping("/{id}/encaminhamento")
    public ResponseEntity<ConsultaEspecializada> encaminhar(@PathVariable Long id,
            @Valid @RequestBody PedidoEncaminhamento pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atendimentoService.encaminhar(id,
                pedido.profissionalId(), pedido.data(), pedido.horario(), pedido.especialidade(), pedido.motivo()));
    }

    @PutMapping("/{id}/observacoes")
    public ResponseEntity<Atendimento> registrarObservacoes(@PathVariable Long id,
            @RequestBody RegistroObservacoes corpo) {
        return ResponseEntity.ok(atendimentoService.registrarObservacoes(id, corpo.observacoes()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Atendimento> atualizarStatus(@PathVariable Long id, @RequestParam StatusConsulta status) {
        return ResponseEntity.ok(atendimentoService.atualizarStatusConsulta(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarConsulta(@PathVariable Long id) {
        atendimentoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    public record RegistroObservacoes(String observacoes) {
    }

    public record PedidoEncaminhamento(
            @NotNull(message = "Informe o especialista.") Long profissionalId,
            @NotNull(message = "Informe a data da consulta especializada.") LocalDate data,
            @NotNull(message = "Informe o horário da consulta especializada.") LocalTime horario,
            @NotBlank(message = "Informe a especialidade.") String especialidade,
            @NotBlank(message = "Informe o motivo do encaminhamento.") String motivo) {
    }
}
