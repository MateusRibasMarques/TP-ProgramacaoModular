package com.example.back.service;

import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.exceptions.RegistroDuplicadoException;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.ProfissionalRepository;
import org.springframework.stereotype.Service;

@Service
public class ProfissionalService extends ServicoCrud<Profissional, Long> {

    private final ProfissionalRepository profissionalRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository,
            AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository) {
        super(profissionalRepository, "Profissional não encontrado.");
        this.profissionalRepository = profissionalRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public Profissional salvar(Profissional profissional) {
        profissional.setId(null);
        if (profissionalRepository.existsByRegistroProfissionalIgnoreCase(profissional.getRegistroProfissional())) {
            throw new RegistroDuplicadoException("Já existe um profissional com este registro profissional.");
        }
        return repositorio.save(profissional);
    }

    public Profissional atualizar(Long id, Profissional dados) {
        Profissional existente = buscarPorId(id);

        if (!existente.getClass().equals(dados.getClass())) {
            throw new DadosInvalidosException("Não é possível alterar o tipo do profissional.");
        }

        if (profissionalRepository.existsByRegistroProfissionalIgnoreCaseAndIdNot(
                dados.getRegistroProfissional(), id)) {
            throw new RegistroDuplicadoException("Já existe um profissional com este registro profissional.");
        }

        existente.atualizarCom(dados);
        return repositorio.save(existente);
    }

    @Override
    protected void validarExclusao(Long id, Profissional profissional) {
        if (atendimentoRepository.existsByProfissionalResponsavelId(id)
                || internacaoRepository.existsByProfissionalResponsavel_Id(id)) {
            throw new RecursoEmUsoException(
                    "O profissional possui atendimentos ou internações registrados e não pode ser excluído.");
        }
    }
}
