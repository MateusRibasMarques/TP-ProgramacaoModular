package com.example.back.service;

import com.example.back.exceptions.RecursoNaoEncontradoException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public abstract class ServicoCrud<T, ID> {

    protected final JpaRepository<T, ID> repositorio;
    private final String mensagemNaoEncontrado;

    protected ServicoCrud(JpaRepository<T, ID> repositorio, String mensagemNaoEncontrado) {
        this.repositorio = repositorio;
        this.mensagemNaoEncontrado = mensagemNaoEncontrado;
    }

    public List<T> listarTodos() {
        return repositorio.findAll();
    }

    public T buscarPorId(ID id) {
        if (id == null) {
            throw new RecursoNaoEncontradoException(mensagemNaoEncontrado);
        }
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(mensagemNaoEncontrado));
    }

    public void excluir(ID id) {
        T entidade = buscarPorId(id);
        validarExclusao(id, entidade);
        repositorio.delete(entidade);
    }

    protected void validarExclusao(ID id, T entidade) {
    }
}
