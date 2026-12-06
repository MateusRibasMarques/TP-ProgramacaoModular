package com.example.back.service;

import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.model.paciente.Paciente;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.PacienteRepository;
import org.springframework.stereotype.Service;

@Service
public class PacienteService extends ServicoCrud<Paciente, Long> {

    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;

    public PacienteService(PacienteRepository pacienteRepository,
            AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository) {
        super(pacienteRepository, "Paciente não encontrado.");
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public Paciente salvar(Paciente paciente) {
        paciente.setId(null);
        return repositorio.save(paciente);
    }

    public Paciente atualizar(Long id, Paciente pacienteAtualizado) {
        Paciente pacienteExistente = buscarPorId(id);
        pacienteExistente.setNome(pacienteAtualizado.getNome());
        pacienteExistente.setCpf(pacienteAtualizado.getCpf());
        pacienteExistente.setDataNascimento(pacienteAtualizado.getDataNascimento());
        pacienteExistente.setTelefone(pacienteAtualizado.getTelefone());
        pacienteExistente.setEndereco(pacienteAtualizado.getEndereco());
        pacienteExistente.setEmail(pacienteAtualizado.getEmail());
        return repositorio.save(pacienteExistente);
    }

    @Override
    protected void validarExclusao(Long id, Paciente paciente) {
        if (atendimentoRepository.existsByPacienteId(id) || internacaoRepository.existsByPaciente_Id(id)) {
            throw new RecursoEmUsoException(
                    "O paciente possui atendimentos ou internações registrados e não pode ser excluído.");
        }
    }
}
