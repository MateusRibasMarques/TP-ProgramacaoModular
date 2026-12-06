package com.example.back.service;

import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.model.profissional.Cirurgiao;
import com.example.back.model.profissional.MedicoEspecialista;
import com.example.back.model.profissional.Profissional;
import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.ProfissionalRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository,
            AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository) {
        this.profissionalRepository = profissionalRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public List<Profissional> listarTodos() {
        return profissionalRepository.findAll();
    }

    public Profissional buscarPorId(Long id) {
        return profissionalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Profissional não encontrado."
                ));
    }

    public Profissional salvar(Profissional profissional) {
        return profissionalRepository.save(profissional);
    }

    public Profissional atualizar(Long id, Profissional dados) {
        Profissional existente = buscarPorId(id);

        if (!existente.getClass().equals(dados.getClass())) {
            throw new DadosInvalidosException("Não é possível alterar o tipo do profissional.");
        }

        existente.setNome(dados.getNome());
        existente.setRegistroProfissional(dados.getRegistroProfissional());
        existente.setTelefone(dados.getTelefone());
        existente.setEmail(dados.getEmail());

        if (existente instanceof MedicoEspecialista especialista) {
            especialista.setEspecialidade(((MedicoEspecialista) dados).getEspecialidade());
        } else if (existente instanceof Cirurgiao cirurgiao) {
            cirurgiao.setAreaAtuacaoCirurgica(((Cirurgiao) dados).getAreaAtuacaoCirurgica());
        }

        return profissionalRepository.save(existente);
    }

    public void excluir(Long id) {
        if (!profissionalRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Profissional não encontrado.");
        }
        if (atendimentoRepository.existsByProfissionalResponsavelId(id)
                || internacaoRepository.existsByProfissionalResponsavel_Id(id)) {
            throw new RecursoEmUsoException(
                    "O profissional possui atendimentos ou internações registrados e não pode ser excluído.");
        }

        profissionalRepository.deleteById(id);
    }
}