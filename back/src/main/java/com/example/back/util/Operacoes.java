package com.example.back.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class Operacoes {

    private Operacoes() {
    }

    public static <T> List<T> filtrar(Collection<T> itens, Predicate<? super T> criterio) {
        return itens.stream().filter(criterio).collect(Collectors.toList());
    }

    public static <T> List<T> filtrarOrdenando(Collection<T> itens, Predicate<? super T> criterio,
            Comparator<? super T> ordem) {
        return itens.stream().filter(criterio).sorted(ordem).collect(Collectors.toList());
    }

    public static <T> long contar(Collection<T> itens, Predicate<? super T> criterio) {
        return itens.stream().filter(criterio).count();
    }

    public static <T, K> Map<K, Long> contarPor(Collection<T> itens,
            Function<? super T, ? extends K> classificador) {
        return itens.stream()
                .collect(Collectors.groupingBy(classificador, LinkedHashMap::new, Collectors.counting()));
    }
}
