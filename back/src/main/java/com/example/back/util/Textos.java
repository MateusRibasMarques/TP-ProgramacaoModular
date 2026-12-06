package com.example.back.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Textos {

    private Textos() {
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static boolean equivalentes(String a, String b) {
        return !normalizar(a).isEmpty() && normalizar(a).equals(normalizar(b));
    }
}
