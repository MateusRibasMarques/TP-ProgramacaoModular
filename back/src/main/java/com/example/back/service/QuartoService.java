package com.example.back.service;

import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.exceptions.RegistroDuplicadoException;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.QuartoRepository;
import com.example.back.util.Filtros;
import com.example.back.util.Operacoes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuartoService extends ServicoCrud<Quarto, Long> {

    private final QuartoRepository quartoRepository;
    private final InternacaoRepository internacaoRepository;

    public QuartoService(QuartoRepository quartoRepository, InternacaoRepository internacaoRepository) {
        super(quartoRepository, "Quarto não encontrado.");
        this.quartoRepository = quartoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public List<Quarto> listarDisponiveis() {
        return Operacoes.filtrar(repositorio.findAll(), Filtros.quartoComVaga());
    }

    @Transactional
    public Quarto salvar(Quarto quarto) {
        quarto.setId(null);
        quarto.validarCapacidade();
        if (quartoRepository.existsByNumeroIgnoreCase(quarto.getNumero())) {
            throw new RegistroDuplicadoException("Já existe um quarto com este número.");
        }
        return repositorio.save(quarto);
    }

    @Transactional
    public Quarto atualizar(Long id, Quarto quartoAtualizado) {
        Quarto quartoExistente = buscarPorId(id);
        if (quartoRepository.existsByNumeroIgnoreCaseAndIdNot(quartoAtualizado.getNumero(), id)) {
            throw new RegistroDuplicadoException("Já existe um quarto com este número.");
        }
        quartoExistente.atualizarCom(quartoAtualizado);
        return repositorio.save(quartoExistente);
    }

    @Transactional
    public Quarto ocuparLeito(Long quartoId) {
        Quarto quarto = buscarPorId(quartoId);
        quarto.adicionarPaciente();
        return repositorio.save(quarto);
    }

    @Transactional
    public Quarto liberarLeito(Long quartoId) {
        Quarto quarto = buscarPorId(quartoId);
        quarto.removerPaciente();
        return repositorio.save(quarto);
    }

    @Override
    protected void validarExclusao(Long id, Quarto quarto) {
        if (quarto.getOcupacaoAtual() > 0) {
            throw new RecursoEmUsoException("Não é possível excluir um quarto com pacientes internados.");
        }
        if (internacaoRepository.existsByQuarto_Id(id)) {
            throw new RecursoEmUsoException(
                    "O quarto possui histórico de internações e não pode ser excluído.");
        }
    }
}
