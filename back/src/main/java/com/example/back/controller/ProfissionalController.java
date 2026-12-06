package com.example.back.controller;

import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.profissional.Profissional;
import com.example.back.service.ProfissionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/profissionais")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    public ProfissionalController(ProfissionalService profissionalService) {
        this.profissionalService = profissionalService;
    }

    @GetMapping
    public List<Profissional> listar(@RequestParam(required = false) String especialidade,
            @RequestParam(required = false) LocalDate data,
            @RequestParam(required = false) LocalTime horario,
            @RequestParam(required = false) Integer duracao) {
        return profissionalService.listarDisponiveis(especialidade, data, horario, duracao);
    }

    @GetMapping("/{id}/procedimentos")
    public List<ProcedimentoCirurgico> listarProcedimentos(@PathVariable Long id) {
        return profissionalService.listarProcedimentos(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Profissional> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(profissionalService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Profissional> salvar(@Valid @RequestBody Profissional profissional) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profissionalService.salvar(profissional));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Profissional> atualizar(@PathVariable Long id, @Valid @RequestBody Profissional profissional) {
        return ResponseEntity.ok(profissionalService.atualizar(id, profissional));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        profissionalService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}