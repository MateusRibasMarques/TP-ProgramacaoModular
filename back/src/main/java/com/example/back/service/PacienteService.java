package com.example.back.service;

import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.model.paciente.Paciente;
import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;

    public PacienteService(PacienteRepository pacienteRepository,
            AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository) {
        this.pacienteRepository = pacienteRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
    }

    public Paciente salvar(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    public Paciente atualizar(Long id, Paciente pacienteAtualizado) {
        Paciente pacienteExistente = buscarPorId(id);
        pacienteExistente.setNome(pacienteAtualizado.getNome());
        pacienteExistente.setCpf(pacienteAtualizado.getCpf());
        pacienteExistente.setDataNascimento(pacienteAtualizado.getDataNascimento());
        pacienteExistente.setTelefone(pacienteAtualizado.getTelefone());
        pacienteExistente.setEndereco(pacienteAtualizado.getEndereco());
        pacienteExistente.setEmail(pacienteAtualizado.getEmail());
        
        return pacienteRepository.save(pacienteExistente);
    }

    public void excluir(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Paciente não encontrado.");
        }
        if (atendimentoRepository.existsByPacienteId(id) || internacaoRepository.existsByPaciente_Id(id)) {
            throw new RecursoEmUsoException(
                    "O paciente possui atendimentos ou internações registrados e não pode ser excluído.");
        }
        pacienteRepository.deleteById(id);
    }
}