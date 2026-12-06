package com.example.back.util;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.exceptions.TransicaoInvalidaException;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class MaquinaEstados<S extends Enum<S>> {

    private final Map<S, Map<AcaoAtendimento, S>> transicoes;

    public MaquinaEstados(Class<S> tipoEstado) {
        this.transicoes = new EnumMap<>(tipoEstado);
    }

    public MaquinaEstados<S> permitir(S origem, AcaoAtendimento acao, S destino) {
        transicoes.computeIfAbsent(origem, chave -> new EnumMap<>(AcaoAtendimento.class)).put(acao, destino);
        return this;
    }

    public Set<AcaoAtendimento> acoesPermitidas(S estado) {
        Map<AcaoAtendimento, S> saidas = transicoes.get(estado);
        return saidas == null ? Set.of() : Set.copyOf(saidas.keySet());
    }

    public boolean isFinal(S estado) {
        return acoesPermitidas(estado).isEmpty();
    }

    public S aplicar(S estado, AcaoAtendimento acao) {
        Map<AcaoAtendimento, S> saidas = transicoes.get(estado);
        S destino = saidas == null ? null : saidas.get(acao);
        if (destino == null) {
            throw new TransicaoInvalidaException("A ação '" + acao.getRotulo()
                    + "' não é permitida para um atendimento na situação " + estado.name() + ".");
        }
        return destino;
    }
}
